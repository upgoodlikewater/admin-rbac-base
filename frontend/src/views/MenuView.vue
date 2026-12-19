<template>
  <div class="page-card">
    <div class="toolbar">
      <span class="hint">菜单树：M 目录 / C 菜单 / F 按钮；按钮通过权限标识控制接口访问。</span>
      <el-button v-if="auth.hasPerm('system:menu:add')" type="primary" @click="openCreate">
        新增菜单
      </el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border row-key="id" default-expand-all :tree-props="{ children: 'children' }">
      <el-table-column prop="menuName" label="名称" min-width="160" />
      <el-table-column label="类型" width="80">
        <template #default="{ row }">
          <el-tag :type="typeTag(row.menuType)" size="small">{{ typeText(row.menuType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="perms" label="权限标识" min-width="170" />
      <el-table-column prop="path" label="路由" min-width="120" />
      <el-table-column prop="component" label="组件" min-width="150" show-overflow-tooltip />
      <el-table-column prop="sort" label="排序" width="70" />
      <el-table-column label="显示" width="70">
        <template #default="{ row }">
          <el-tag :type="row.visible === 1 ? 'success' : 'info'" size="small">
            {{ row.visible === 1 ? '是' : '否' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="70">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="auth.hasPerm('system:menu:edit')" link type="primary" @click="openEdit(row)">
            编辑
          </el-button>
          <el-popconfirm
            v-if="auth.hasPerm('system:menu:delete')"
            title="确定删除该菜单吗？"
            @confirm="onDelete(row)"
          >
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="上级菜单">
          <el-tree-select
            v-model="form.parentId"
            :data="rows"
            :props="{ label: 'menuName', children: 'children' }"
            node-key="id"
            check-strictly
            :render-after-expand="false"
            clearable
            placeholder="不选表示根节点"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="类型" prop="menuType">
          <el-radio-group v-model="form.menuType">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="名称" prop="menuName">
          <el-input v-model="form.menuName" />
        </el-form-item>
        <el-form-item label="权限标识" prop="perms">
          <el-input v-model="form.perms" placeholder="如 system:user:add（按钮类型必填）" />
        </el-form-item>
        <el-form-item label="路由">
          <el-input v-model="form.path" placeholder="如 /system/user" />
        </el-form-item>
        <el-form-item label="组件路径">
          <el-input v-model="form.component" placeholder="如 system/user/index" />
        </el-form-item>
        <el-form-item label="图标">
          <el-input v-model="form.icon" placeholder="Element Plus 图标名，如 User" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" />
        </el-form-item>
        <el-form-item label="显示">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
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
import { getMenuTree, createMenu, updateMenu, deleteMenu } from '../api/menu'

const rows = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  parentId: undefined,
  menuName: '',
  menuType: 'C',
  perms: '',
  path: '',
  component: '',
  icon: '',
  sort: 0,
  visible: 1,
  status: 1
})

const dialogTitle = computed(() => (form.id ? '编辑菜单' : '新增菜单'))

const rules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择类型', trigger: 'change' }],
  perms: [
    {
      validator: (rule, value, callback) => {
        if (form.menuType === 'F' && !value) {
          return callback(new Error('按钮类型必须填写权限标识'))
        }
        return callback()
      },
      trigger: 'blur'
    }
  ]
}

function typeText(type) {
  return { M: '目录', C: '菜单', F: '按钮' }[type] || type
}

function typeTag(type) {
  return { M: 'warning', C: 'primary', F: 'success' }[type] || 'info'
}

async function load() {
  loading.value = true
  try {
    rows.value = (await getMenuTree()) || []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  Object.assign(form, {
    id: null,
    parentId: undefined,
    menuName: '',
    menuType: 'C',
    perms: '',
    path: '',
    component: '',
    icon: '',
    sort: 0,
    visible: 1,
    status: 1
  })
  dialogVisible.value = true
}

function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    parentId: row.parentId && row.parentId !== 0 ? row.parentId : undefined,
    menuName: row.menuName,
    menuType: row.menuType,
    perms: row.perms || '',
    path: row.path || '',
    component: row.component || '',
    icon: row.icon || '',
    sort: row.sort ?? 0,
    visible: row.visible,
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
      menuName: form.menuName,
      menuType: form.menuType,
      perms: form.perms,
      path: form.path,
      component: form.component,
      icon: form.icon,
      sort: form.sort,
      visible: form.visible,
      status: form.status
    }
    if (form.id) {
      await updateMenu(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createMenu(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await deleteMenu(row.id)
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
