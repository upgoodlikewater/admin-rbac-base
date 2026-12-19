<template>
  <div class="page-card">
    <div class="toolbar">
      <el-form :inline="true" :model="query">
        <el-form-item label="登录名">
          <el-input v-model="query.username" placeholder="模糊查询" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="query.nickname" placeholder="模糊查询" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 100px">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>
      <el-button v-if="auth.hasPerm('system:user:add')" type="primary" @click="openCreate">
        新增用户
      </el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="登录名" />
      <el-table-column prop="nickname" label="昵称" />
      <el-table-column prop="deptName" label="部门" />
      <el-table-column prop="email" label="邮箱" show-overflow-tooltip />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column label="角色" min-width="140">
        <template #default="{ row }">
          <el-tag v-for="name in row.roleNames" :key="name" size="small" style="margin-right: 4px">
            {{ name }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
            {{ row.status === 1 ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" width="170">
        <template #default="{ row }">{{ formatTime(row.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="220" fixed="right">
        <template #default="{ row }">
          <el-button v-if="auth.hasPerm('system:user:edit')" link type="primary" @click="openEdit(row)">
            编辑
          </el-button>
          <el-button v-if="auth.hasPerm('system:user:resetPwd')" link type="warning" @click="onResetPwd(row)">
            重置密码
          </el-button>
          <el-popconfirm
            v-if="auth.hasPerm('system:user:delete')"
            title="确定删除该用户吗？"
            @confirm="onDelete(row)"
          >
            <template #reference>
              <el-button link type="danger">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="load"
        @current-change="load"
      />
    </div>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item v-if="!form.id" label="登录名" prop="username">
          <el-input v-model="form.username" placeholder="字母/数字，唯一" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6~32 位" />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="必填" />
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.deptId" clearable placeholder="不选表示未分配" style="width: 100%">
            <el-option v-for="dept in deptOptions" :key="dept.id" :label="dept.label" :value="dept.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="form.phone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">正常</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="form.roleIds" multiple placeholder="不选表示无角色" style="width: 100%">
            <el-option v-for="role in roleOptions" :key="role.id" :label="role.roleName" :value="role.id" />
          </el-select>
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { auth } from '../store/auth'
import { formatTime } from '../utils/format'
import { pageUsers, getUser, createUser, updateUser, deleteUser, resetPassword } from '../api/user'
import { listRoles } from '../api/role'
import { getDeptTree } from '../api/dept'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, username: '', nickname: '', status: undefined })

const roleOptions = ref([])
const deptOptions = ref([])

const dialogVisible = ref(false)
const saving = ref(false)
const formRef = ref()
const form = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  deptId: undefined,
  email: '',
  phone: '',
  status: 1,
  roleIds: []
})

const dialogTitle = computed(() => (form.id ? '编辑用户' : '新增用户'))

function validateEmail(rule, value, callback) {
  if (!value) {
    return callback()
  }
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) ? callback() : callback(new Error('邮箱格式不正确'))
}

const rules = {
  username: [{ required: true, message: '请输入登录名', trigger: 'blur' }],
  password: [{ required: true, min: 6, max: 32, message: '密码长度 6~32 位', trigger: 'blur' }],
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const page = await pageUsers({ ...query })
    rows.value = page.records || []
    total.value = Number(page.total || 0)
  } finally {
    loading.value = false
  }
}

function onSearch() {
  query.pageNum = 1
  load()
}

function onReset() {
  query.username = ''
  query.nickname = ''
  query.status = undefined
  query.pageNum = 1
  load()
}

function flattenDept(nodes, prefix = '', out = []) {
  for (const node of nodes || []) {
    out.push({ id: node.id, label: prefix + node.deptName })
    if (node.children?.length) {
      flattenDept(node.children, prefix + '　', out)
    }
  }
  return out
}

async function loadOptions() {
  try {
    const needRoles = auth.hasPerm('system:role:list')
    const needDepts = auth.hasPerm('system:dept:list')
    const [roles, depts] = await Promise.all([
      needRoles ? listRoles() : Promise.resolve([]),
      needDepts ? getDeptTree() : Promise.resolve([])
    ])
    roleOptions.value = roles || []
    deptOptions.value = flattenDept(depts || [])
  } catch (e) {
    // 提示已经由请求拦截器弹出
  }
}

function openCreate() {
  Object.assign(form, {
    id: null,
    username: '',
    password: '',
    nickname: '',
    deptId: undefined,
    email: '',
    phone: '',
    status: 1,
    roleIds: []
  })
  dialogVisible.value = true
  loadOptions()
}

async function openEdit(row) {
  const user = await getUser(row.id)
  Object.assign(form, {
    id: user.id,
    username: user.username,
    password: '',
    nickname: user.nickname || '',
    deptId: user.deptId && user.deptId !== 0 ? user.deptId : undefined,
    email: user.email || '',
    phone: user.phone || '',
    status: user.status,
    roleIds: user.roleIds || []
  })
  dialogVisible.value = true
  loadOptions()
}

async function onSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  saving.value = true
  try {
    if (form.id) {
      // 修改接口约定：字段不传 = 不改；传 "" = 清空可选字段（邮箱/手机号）
      const payload = {
        nickname: form.nickname,
        deptId: form.deptId ? form.deptId : 0,
        email: form.email || '',
        phone: form.phone || '',
        status: form.status,
        roleIds: form.roleIds
      }
      await updateUser(form.id, payload)
      ElMessage.success('修改成功')
    } else {
      await createUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        deptId: form.deptId ? form.deptId : 0,
        email: form.email || '',
        phone: form.phone || '',
        status: form.status,
        roleIds: form.roleIds
      })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    await load()
  } finally {
    saving.value = false
  }
}

async function onResetPwd(row) {
  const result = await ElMessageBox.prompt('请输入新密码（6~32 位）', `重置 ${row.username} 的密码`, {
    inputPattern: /^.{6,32}$/,
    inputErrorMessage: '密码长度需为 6~32 位',
    confirmButtonText: '确定',
    cancelButtonText: '取消'
  }).catch(() => null)
  if (!result) {
    return
  }
  await resetPassword(row.id, result.value)
  ElMessage.success('密码已重置')
}

async function onDelete(row) {
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>
