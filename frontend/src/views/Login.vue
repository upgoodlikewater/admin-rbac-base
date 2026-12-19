<template>
  <div class="login-wrap">
    <el-card class="login-card" shadow="always">
      <h2 class="title">admin-rbac-base</h2>
      <p class="subtitle">通用后台管理底座 · RBAC 权限 + 操作日志</p>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="0" @keyup.enter="onSubmit">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="账号" size="large" clearable />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password />
        </el-form-item>
        <el-button type="primary" size="large" class="submit" :loading="loading" @click="onSubmit">
          登录
        </el-button>
      </el-form>

      <div class="tips">
        演示账号：<br />
        admin / Admin@123（超级管理员）<br />
        operator / Operator@123（运营：只读用户列表 + 操作日志）
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { login, getMe } from '../api/auth'
import { auth } from '../store/auth'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function onSubmit() {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  loading.value = true
  try {
    const data = await login({ username: form.username, password: form.password })
    auth.setToken(data.token)
    // 登录成功后马上拉当前用户、权限和菜单，路由守卫接下来就会放行
    const me = await getMe()
    auth.setUser(me)
    ElMessage.success('登录成功')
    router.push('/home')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d 0%, #305a8a 100%);
}

.login-card {
  width: 380px;
}

.title {
  margin: 0 0 4px;
  text-align: center;
  font-size: 22px;
}

.subtitle {
  margin: 0 0 24px;
  text-align: center;
  color: #909399;
  font-size: 13px;
}

.submit {
  width: 100%;
}

.tips {
  margin-top: 18px;
  font-size: 12px;
  line-height: 1.8;
  color: #909399;
}
</style>
