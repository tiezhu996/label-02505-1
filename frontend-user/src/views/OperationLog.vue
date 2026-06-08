<template>
  <div class="operation-log">
    <el-card class="toolbar-card" shadow="never">
      <div class="toolbar">
        <div class="toolbar-left">
          <span class="page-desc">查看系统操作日志，按时间倒序展示</span>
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
        <el-table-column prop="username" label="操作用户" min-width="120">
          <template #default="{ row }">
            {{ row.username || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="操作动作" min-width="140">
          <template #default="{ row }">
            <el-tag :type="getActionTagType(row.action)" size="small">
              {{ row.action }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="target" label="操作对象" min-width="160" />
        <el-table-column prop="detail" label="详情" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" min-width="140" />
        <el-table-column prop="createTime" label="操作时间" min-width="180" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { getOperationLogList } from '../api/log'

const loading = ref(false)
const logList = ref([])

const getActionTagType = (action) => {
  if (!action) return 'info'
  if (action.startsWith('USER_DELETE')) return 'danger'
  if (action.startsWith('USER_CREATE')) return 'success'
  if (action.startsWith('USER_UPDATE')) return 'warning'
  if (action.startsWith('LOGIN_FAILED')) return 'danger'
  if (action.startsWith('LOGIN')) return 'primary'
  if (action.startsWith('LOGOUT')) return 'info'
  return 'info'
}

const loadLogs = async () => {
  loading.value = true
  try {
    const res = await getOperationLogList()
    logList.value = res.data || []
  } catch (error) {
    // 错误已在拦截器处理
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadLogs()
})
</script>

<style scoped>
.operation-log {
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

.page-desc {
  color: #888;
  font-size: 14px;
}

.table-card {
  border-radius: 12px;
}
</style>
