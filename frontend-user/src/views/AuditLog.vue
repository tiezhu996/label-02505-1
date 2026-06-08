<template>
  <div class="audit-log">
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar">
        <div class="toolbar-left">
          <span class="toolbar-title">操作日志</span>
        </div>
        <div class="toolbar-right">
          <el-button :icon="Refresh" @click="loadLogs">刷新</el-button>
        </div>
      </div>
    </el-card>

    <el-card class="table-card" shadow="never">
      <el-table
        v-loading="loading"
        :data="logList"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="操作人" width="120" />
        <el-table-column label="操作类型" width="140">
          <template #default="{ row }">
            <el-tag :type="getOperationTagType(row.operation)" size="small">
              {{ formatOperation(row.operation) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="target" label="操作对象" min-width="120" />
        <el-table-column prop="detail" label="详情" min-width="140" />
        <el-table-column prop="ip" label="IP" width="140" />
        <el-table-column prop="createTime" label="操作时间" width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getAuditLogList } from '../api/audit'

const loading = ref(false)
const logList = ref([])

const operationMap = {
  'auth:login': '登录',
  'user:create': '创建用户',
  'user:update': '更新用户',
  'user:delete': '删除用户'
}

const formatOperation = (operation) => {
  return operationMap[operation] || operation
}

const getOperationTagType = (operation) => {
  if (operation === 'user:delete') return 'danger'
  if (operation === 'user:create') return 'success'
  if (operation === 'user:update') return 'warning'
  if (operation === 'auth:login') return 'primary'
  return 'info'
}

const loadLogs = async () => {
  loading.value = true
  try {
    const res = await getAuditLogList()
    logList.value = res.data
  } catch (error) {
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.audit-log {
  width: 100%;
}

.toolbar-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.toolbar-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.table-card {
  border-radius: 12px;
}
</style>
