<template>
  <el-sub-menu v-if="menu.menuType === 'M' && menu.children && menu.children.length" :index="String(menu.id)">
    <template #title>
      <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
      <span>{{ menu.menuName }}</span>
    </template>
    <sidebar-item v-for="child in menu.children" :key="child.id" :menu="child" />
  </el-sub-menu>
  <el-menu-item v-else :index="menu.path || String(menu.id)">
    <el-icon v-if="menu.icon"><component :is="menu.icon" /></el-icon>
    <template #title>{{ menu.menuName }}</template>
  </el-menu-item>
</template>

<script setup>
defineOptions({ name: 'SidebarItem' })

defineProps({
  menu: {
    type: Object,
    required: true
  }
})
</script>
