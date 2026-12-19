<template>
  <el-container class="layout">
    <el-aside width="220px" class="sidebar">
      <div class="logo">admin-rbac-base</div>
      <el-menu
        :default-active="route.path"
        router
        background-color="#1f2d3d"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        <sidebar-item v-for="menu in menus" :key="menu.id" :menu="menu" />
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div class="header-title">{{ route.meta.title || '' }}</div>
        <el-dropdown @command="onCommand">
          <span class="user">
            {{ nickname }}
            <el-icon style="margin-left: 4px"><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import SidebarItem from './SidebarItem.vue'
import { auth } from '../store/auth'
import { logout } from '../api/auth'

const route = useRoute()
const router = useRouter()

// 侧边栏菜单来自 /auth/me 返回的菜单树（后端已经按角色过滤过）
const menus = computed(() => auth.user?.menus || [])
const nickname = computed(() => auth.user?.nickname || auth.user?.username || '未登录')

async function onCommand(command) {
  if (command !== 'logout') {
    return
  }
  try {
    await logout()
  } catch (e) {
    // 就算后端说 token 已失效，也把本地登录态清掉
  }
  auth.clear()
  ElMessage.success('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.layout {
  height: 100%;
}

.sidebar {
  background: #1f2d3d;
  color: #fff;
  display: flex;
  flex-direction: column;
}

.logo {
  height: 56px;
  line-height: 56px;
  text-align: center;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  border-bottom: 1px solid #2c3e50;
}

.sidebar .el-menu {
  border-right: none;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  height: 56px;
}

.header-title {
  font-size: 16px;
  font-weight: 500;
}

.user {
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  color: #303133;
}

.main {
  padding: 16px;
  overflow: auto;
}
</style>
