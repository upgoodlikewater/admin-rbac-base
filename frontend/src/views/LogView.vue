<template>
  <div class="page-card">
    <div class="toolbar">
      <el-form :inline="true" :model="query">
        <el-form-item label="操作人">
          <el-input v-model="query.username" placeholder="登录名" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="模块">
          <el-input v-model="query.module" placeholder="如 用户管理" clearable @keyup.enter="onSearch" />
        </el-form-item>
        <el-form-item label="结果">
          <el-select v-model="query.success" placeholder="全部" clearable style="width: 100px">
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSearch">查询</el-button>
          <el-button @click="onReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column type="expand">
        <template #default="{ row }">
          <div class="detail">
            <div><b>请求参数：</b>{{ row.requestParams || '-' }}</div>
            <div><b>错误信息：</b>{{ row.errorMsg || '-' }}</div>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="username" label="操作人" width="100" />
      <el-table-column prop="module" label="模块" width="110" />
      <el-table-column prop="operation" label="操作" width="120" />
      <el-table-column label="请求" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">{{ row.requestMethod }} {{ row.requestUrl }}</template>
      </el-table-column>
      <el-table-column prop="ip" label="IP" width="120" />
      <el-table-column label="结果" width="80">
        <template #default="{ row }">
          <el-tag :type="row.success === 1 ? 'success' : 'danger'" size="small">
            {{ row.success === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="耗时(ms)" width="90">
        <template #default="{ row }">{{ row.costMs }}</template>
      </el-table-column>
      <el-table-column label="操作时间" width="170">
        <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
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
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { formatTime } from '../utils/format'
import { pageLogs } from '../api/log'

const rows = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ pageNum: 1, pageSize: 10, username: '', module: '', success: undefined })

async function load() {
  loading.value = true
  try {
    const page = await pageLogs({ ...query })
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
  query.module = ''
  query.success = undefined
  query.pageNum = 1
  load()
}

onMounted(load)
</script>

<style scoped>
.detail {
  padding: 8px 40px;
  line-height: 1.9;
  color: #606266;
  word-break: break-all;
}
</style>
