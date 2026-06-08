<template>
  <div class="home-container">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :span="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);">
              <el-icon><User /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.userCount }}</span>
              <span class="stat-label">用户总数</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);">
              <el-icon><Avatar /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.roleCount }}</span>
              <span class="stat-label">角色数量</span>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-icon" style="background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);">
              <el-icon><Key /></el-icon>
            </div>
            <div class="stat-info">
              <span class="stat-value">{{ stats.permissionCount }}</span>
              <span class="stat-label">权限数量</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 欢迎卡片 -->
    <el-card class="welcome-card" shadow="never">
      <div class="welcome-content">
        <div class="welcome-icon">
          <el-icon><Sunny /></el-icon>
        </div>
        <div class="welcome-text">
          <h2>欢迎使用权限管理系统</h2>
          <p>本系统基于 Apache Shiro + JWT 实现用户认证与授权</p>
        </div>
      </div>
      
      <el-divider />
      
      <div class="user-details">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="当前用户">
            {{ userStore.username }}
          </el-descriptions-item>
          <el-descriptions-item label="用户昵称">
            {{ userStore.nickname }}
          </el-descriptions-item>
          <el-descriptions-item label="拥有角色">
            <el-tag 
              v-for="role in userStore.roles" 
              :key="role"
              :type="getRoleTagType(role)"
              class="role-tag"
            >
              {{ role }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="权限列表">
            <el-tag 
              v-for="perm in userStore.permissions" 
              :key="perm"
              type="success"
              class="perm-tag"
            >
              {{ perm }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>

    <!-- 功能说明 -->
    <el-row :gutter="20" class="feature-cards">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Lock /></el-icon>
              <span>认证功能</span>
            </div>
          </template>
          <ul class="feature-list">
            <li>用户名密码登录验证</li>
            <li>JWT 令牌生成与验证</li>
            <li>Token 自动续期机制</li>
            <li>安全的密码加密存储</li>
          </ul>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <el-icon><Setting /></el-icon>
              <span>授权功能</span>
            </div>
          </template>
          <ul class="feature-list">
            <li>基于角色的访问控制 (RBAC)</li>
            <li>细粒度的权限管理</li>
            <li>Shiro 注解式权限控制</li>
            <li>动态权限分配</li>
          </ul>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { User, Avatar, Key, Sunny, Lock, Setting } from '@element-plus/icons-vue'
import { useUserStore } from '../stores/user'
import { getUserList } from '../api/user'

const userStore = useUserStore()

const getRoleTagType = (role) => {
  if (role === 'ADMIN') return 'danger'
  if (role === 'AUDITOR') return 'warning'
  return 'primary'
}

const stats = ref({
  userCount: 0,
  roleCount: 3,
  permissionCount: 5
})

onMounted(async () => {
  // 尝试获取用户数量
  try {
    if (userStore.hasPermission('user:view')) {
      const res = await getUserList()
      stats.value.userCount = res.data.length
    } else {
      stats.value.userCount = '-'
    }
  } catch (error) {
    stats.value.userCount = '-'
  }
})
</script>

<style scoped>
.home-container {
  max-width: 1200px;
  margin: 0 auto;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 28px;
}

.stat-info {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 32px;
  font-weight: 700;
  color: #333;
}

.stat-label {
  font-size: 14px;
  color: #999;
}

.welcome-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.welcome-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.welcome-icon {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  color: #ff8c00;
}

.welcome-text h2 {
  margin: 0 0 8px;
  color: #333;
  font-size: 22px;
}

.welcome-text p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.user-details {
  margin-top: 16px;
}

.role-tag, .perm-tag {
  margin-right: 8px;
  margin-bottom: 4px;
}

.feature-cards {
  margin-top: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #333;
}

.card-header .el-icon {
  color: #667eea;
}

.feature-list {
  padding-left: 20px;
  margin: 0;
  color: #666;
  line-height: 2;
}

.feature-list li {
  margin: 8px 0;
}
</style>
