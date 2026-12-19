<template>
  <div class="page-card">
    <div class="toolbar">
      <el-form :inline="true">
        <el-form-item label="角色名称">
          <el-input v-model="keyword" placeholder="模糊查询" clearable @keyup.enter="load" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
        </el-form-item>
      </el-form>
      <el-button v-if="auth.hasPerm('system:role:add')" type="primary" @click="openCreate">
        新增角色
      </el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="roleCode" label="角色编码" />
      <el-table-column prop="roleName" label="角色名称" />
      <el-table-column prop="sort" label="排序" width="80" />
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="菜单数" width="90">
        <template #default="{ row }">{{ (row.menuIds || []).length }}</template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" show-overflow-tooltip />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button v-if="auth.hasPerm('system:role:edit')" link type="primary" @click="openEdit(row)">
            编辑
          </el-button>
          <el-popconfirm
            v-if="auth.hasPerm('system:role:delete')"
            title="确定删除该角色吗？"
            @confirm="onDelete(row)"
          >
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="form.id && form.roleCode === 'ADMIN'" placeholder="如 OPS" />
        </el-form-item>
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" />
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
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="菜单权限">
          <div class="tree-box">
            <el-tree
              ref="treeRef"
              :data="menuTree"
              node-key="id"
              show-checkbox
              :props="{ label: 'menuName', children: 'children' }"
              default-expand-all
            />
          </div>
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
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { auth } from '../store/auth'
import { listRoles, createRole, updateRole, deleteRole } from '../api/role'
import { getMenuTree } from '../api/menu'

const rows = ref([])
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const treeRef = ref()
const menuTree = ref([])
const form = reactive({
  id: null,
  roleCode: '',
  roleName: '',
  sort: 0,
  status: 1,
  remark: '',
  menuIds: []
})

const dialogTitle = computed(() => (form.id ? '编辑角色' : '新增角色'))
const rules = {
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }],
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    rows.value = (await listRoles({ roleName: keyword.value || undefined })) || []
  } finally {
    loading.value = false
  }
}

async function ensureMenuTree() {
  if (!menuTree.value.length) {
    menuTree.value = (await getMenuTree()) || []
  }
}

/** 只取叶子节点的 id：回显时只勾叶子，父节点交给 el-tree 自动算出半选/全选 */
function collectLeafIds(nodes, out = new Set()) {
  for (const node of nodes || []) {
    if (node.children?.length) {
      collectLeafIds(node.children, out)
    } else {
      out.add(node.id)
    }
  }
  return out
}

async function openCreate() {
  Object.assign(form, { id: null, roleCode: '', roleName: '', sort: 0, status: 1, remark: '', menuIds: [] })
  dialogVisible.value = true
  await ensureMenuTree()
  await nextTick()
  treeRef.value?.setCheckedKeys([])
}

async function openEdit(row) {
  Object.assign(form, {
    id: row.id,
    roleCode: row.roleCode,
    roleName: row.roleName,
    sort: row.sort,
    status: row.status,
    remark: row.remark || '',
    menuIds: row.menuIds || []
  })
  dialogVisible.value = true
  await ensureMenuTree()
  await nextTick()
  const leafIds = collectLeafIds(menuTree.value)
  const keys = (row.menuIds || []).filter((id) => leafIds.has(id))
  treeRef.value?.setCheckedKeys(keys)
}

async function onSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    // 保存时把「全选」和「半选（父节点）」都提交，父目录才能出现在侧边栏
    const checked = treeRef.value?.getCheckedKeys() || []
    const halfChecked = treeRef.value?.getHalfCheckedKeys() || []
    const menuIds = [...new Set([...checked, ...halfChecked])]
    const payload = {
      roleCode: form.roleCode,
      roleName: form.roleName,
      sort: form.sort,
      status: form.status,
      remark: form.remark,
      menuIds
    }
    if (form.id) {
      await updateRole(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createRole(payload)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onDelete(row) {
  await deleteRole(row.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

<style scoped>
.tree-box {
  width: 100%;
  max-height: 260px;
  overflow: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 4px 8px;
}
</style>
