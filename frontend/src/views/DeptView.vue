<template>
  <div class="page-card">
    <div class="toolbar">
      <span class="hint">部门仅表示用户归属，不做数据权限范围控制。</span>
      <el-button v-if="auth.hasPerm('system:dept:add')" type="primary" @click="openCreate">
        新增部门
      </el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border row-key="id" default-expand-all :tree-props="{ children: 'children' }">
      <el-table-column prop="deptName" label="部门名称" min-width="200" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="auth.hasPerm('system:dept:edit')" link type="primary" @click="openEdit(row)">
            编辑
          </el-button>
          <el-popconfirm
            v-if="auth.hasPerm('system:dept:delete')"
            title="确定删除该部门吗？"
            @confirm="onDelete(row)"
          >
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="rows"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="id"
            check-strictly
            :render-after-expand="false"
            clearable
            placeholder="不选表示根部门"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auth } from '../store/auth'
import { getDeptTree, createDept, updateDept, deleteDept } from '../api/dept'

const rows = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  parentId: undefined,
  deptName: '',
  sort: 0,
  status: 1
})

const dialogTitle = computed(() => (form.id ? '编辑部门' : '新增部门'))
const rules = {
  deptName: [{ required: true, message: '请输入部门名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = (await getDeptTree()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, { id: null, parentId: undefined, deptName: '', sort: 0, status: 1 })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId && row.parentId !== 0 ? row.parentId : undefined,
    deptName: row.deptName,
    sort: row.sort ?? 0,
    status: row.status
  })
  dialogVisible.value = true
}

async function onSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    const payload = {
      parentId: form.parentId || 0,
      deptName: form.deptName,
      sort: form.sort,
      status: form.status
    }
    if (form.id) {
      await updateDept(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createDept(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await deleteDept(row.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<style scoped>
.hint {
  color: #909399;
  font-size: 13px;
  line-height: 32px;
}
</style>
