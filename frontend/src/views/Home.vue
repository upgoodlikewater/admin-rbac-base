<template>
  <div>
    <el-card shadow="never">
      <h2 class="welcome">欢迎，{{ user?.nickname || user?.username }}</h2>
      <p class="desc">这是作品一「admin-rbac-base」：通用后台管理底座（RBAC 权限 + 操作日志）。</p>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="账号">{{ user?.username }}</el-descriptions-item>
        <el-descriptions-item label="昵称">{{ user?.nickname }}</el-descriptions-item>
        <el-descriptions-item label="部门">{{ user?.deptName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="角色">
          <el-tag v-for="role in user?.roles || []" :key="role" style="margin-right: 6px">{{ role }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="权限标识" :span="2">
          <el-tag v-for="perm in user?.perms || []" :key="perm" type="success" class="perm-tag">
            {{ perm }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never" style="margin-top: 16px">
      <template #header>我的菜单（由 /auth/me 返回，后端按角色过滤）</template>
      <el-tree
        :data="user?.menus || []"
        :props="{ label: 'menuName', children: 'children' }"
        node-key="id"
        default-expand-all
      />
    </el-card>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { auth } from '../store/auth'

const user = computed(() => auth.user)
</script>

<style scoped>
.welcome {
  margin: 0 0 8px;
}

.desc {
  margin: 0 0 16px;
  color: #606266;
}

.perm-tag {
  margin: 2px 4px 2px 0;
}
</style>
