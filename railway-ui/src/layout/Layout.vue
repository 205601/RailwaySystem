<template>
  <el-container class="layout-container">
    <el-aside width="230px" class="sidebar">
      <div class="logo">铁路信息管理</div>
      <el-menu router :default-active="route.path" class="menu">
        <el-menu-item index="/system">系统管理</el-menu-item>
        <el-menu-item index="/equipment">设备管理</el-menu-item>
        <el-menu-item index="/repair">报修管理</el-menu-item>
        <el-menu-item index="/scrap">报废审批</el-menu-item>
        <el-menu-item index="/safety">隐患与培训</el-menu-item>
        <el-menu-item index="/dispatch">调度与日志</el-menu-item>
        <el-menu-item index="/schedule">排班与交接</el-menu-item>
        <el-menu-item index="/notice">通知公告</el-menu-item>
        <el-menu-item index="/dashboard">综合看板</el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="topbar">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand" trigger="click">
            <span class="user-dropdown">
              <el-avatar :size="32" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
              <span class="username">{{ userStore.userInfo.nickname || userStore.userInfo.username || '管理员' }}</span>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="content"><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { ElMessage } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const titleMap = {
  '/system': '系统管理',
  '/equipment': '设备管理',
  '/repair': '报修管理',
  '/scrap': '报废审批',
  '/safety': '隐患与培训',
  '/dispatch': '调度与日志',
  '/schedule': '排班与交接',
  '/notice': '通知公告',
  '/dashboard': '综合看板'
}
const pageTitle = computed(() => titleMap[route.path] || '铁路信息管理系统')

const handleCommand = async (command) => {
  if (command === 'logout') {
    userStore.logout()
    ElMessage.success('已安全退出')
    await router.push('/login')
  } else if (command === 'profile') {
    ElMessage.info('个人中心开发中...')
  }
}
</script>

<style scoped>
.layout-container {
  height: 100vh;
  background: #eef3fb;
}
.sidebar {
  background: linear-gradient(180deg, #163364 0%, #2457a6 56%, #2f6bc3 100%);
  color: #ffffff;
  box-shadow: 4px 0 16px rgba(18, 56, 117, 0.16);
}
.logo {
  height: 70px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 19px;
  font-weight: 700;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
}
.menu {
  border-right: 0;
  background: transparent;
  padding: 10px;
}
.menu :deep(.el-menu-item) {
  height: 44px;
  margin-bottom: 6px;
  border-radius: 10px;
  color: #dbe8ff;
}
.menu :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background: rgba(255, 255, 255, 0.2);
}
.topbar {
  height: 64px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  border-bottom: 1px solid #e7edf9;
  box-shadow: 0 3px 14px rgba(30, 69, 133, 0.05);
}
.title {
  font-size: 19px;
  font-weight: 700;
  color: #1b376d;
}
.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 10px;
}
.username {
  margin-left: 8px;
  font-size: 14px;
  color: #333;
}
.content {
  padding: 20px;
}
</style>
