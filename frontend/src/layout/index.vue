<template>
  <el-container style="height: 100vh">
    <el-aside width="220px" style="background-color: #304156">
      <div class="logo">
        <el-icon :size="28" style="margin-right: 10px"><OfficeBuilding /></el-icon>
        <span>实验室预约系统</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        router
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-sub-menu v-if="isAdmin" index="system">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/role">角色管理</el-menu-item>
          <el-menu-item index="/user">用户管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="lab">
          <template #title>
            <el-icon><OfficeBuilding /></el-icon>
            <span>实验室管理</span>
          </template>
          <el-menu-item index="/laboratory">实验室列表</el-menu-item>
          <el-menu-item index="/equipment">设备管理</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/reservation">
          <el-icon><Calendar /></el-icon>
          <span>预约管理</span>
        </el-menu-item>
        <el-menu-item v-if="isAdmin || isTeacher" index="/approval">
          <el-icon><Check /></el-icon>
          <span>预约审批</span>
        </el-menu-item>
        <el-sub-menu index="record">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>记录管理</span>
          </template>
          <el-menu-item index="/usage-record">使用记录</el-menu-item>
          <el-menu-item index="/violation">违规记录</el-menu-item>
        </el-sub-menu>
        <el-menu-item v-if="isAdmin" index="/statistics">
          <el-icon><DataAnalysis /></el-icon>
          <span>统计分析</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header style="text-align: right; font-size: 12px; background-color: #fff; border-bottom: 1px solid #eee">
        <div class="header-content">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ userInfo.realName || userInfo.username }}
              <el-tag :type="roleTagType" size="small" effect="plain" style="margin-left: 10px">{{ roleName }}</el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main style="background-color: #f0f2f5">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const userInfo = computed(() => userStore.userInfo || {})

const activeMenu = computed(() => route.path)

const isAdmin = computed(() => {
  const roleCode = userInfo.value.roleCode
  return roleCode === 'SUPER_ADMIN' || roleCode === 'ADMIN'
})

const isTeacher = computed(() => userInfo.value.roleCode === 'TEACHER')

const roleName = computed(() => {
  const map = {
    'SUPER_ADMIN': '超级管理员',
    'ADMIN': '管理员',
    'TEACHER': '教师',
    'STUDENT': '学生'
  }
  return map[userInfo.value.roleCode] || '用户'
})

const roleTagType = computed(() => {
  const map = {
    'SUPER_ADMIN': 'danger',
    'ADMIN': 'warning',
    'TEACHER': 'primary',
    'STUDENT': 'success'
  }
  return map[userInfo.value.roleCode] || 'info'
})

const handleCommand = (command) => {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #1a252f;
}

.header-content {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 0 20px;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #666;
  font-size: 14px;
}
</style>
