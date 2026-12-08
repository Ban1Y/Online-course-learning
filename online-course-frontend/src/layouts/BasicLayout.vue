<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="header-inner">
        <div class="logo" @click="router.push('/courses')">
          <el-icon :size="22"><Reading /></el-icon>
          <span>在线课程学习系统</span>
        </div>

        <el-menu
          :default-active="activeMenu"
          class="menu"
          mode="horizontal"
          :ellipsis="false"
          router
        >
          <el-menu-item index="/courses">课程广场</el-menu-item>
          <el-menu-item index="/my">我的学习</el-menu-item>
        </el-menu>

        <el-dropdown @command="onCommand">
          <span class="user">
            <el-avatar :size="28" :src="userStore.user?.avatar || undefined">
              {{ userStore.displayName.slice(0, 1) }}
            </el-avatar>
            <span class="name">{{ userStore.displayName }}</span>
            <el-tag size="small" :type="userStore.isTeacher ? 'warning' : 'success'">
              {{ userStore.roleText }}
            </el-tag>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </el-header>

    <el-main class="main">
      <router-view />
    </el-main>
  </el-container>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 子页面高亮父级菜单
const activeMenu = computed(() => {
  if (route.path.startsWith('/my')) return '/my'
  return '/courses'
})

onMounted(async () => {
  // 刷新页面后同步一次用户信息（失败由拦截器处理）
  if (userStore.isLogin) {
    try {
      await userStore.fetchMe()
    } catch (e) {
      /* 已在拦截器提示 */
    }
  }
})

function onCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  padding: 0;
  height: 56px;
}

.header-inner {
  max-width: 1180px;
  height: 56px;
  margin: 0 auto;
  padding: 0 24px;
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 16px;
  cursor: pointer;
  white-space: nowrap;
  color: #409eff;
}

.menu {
  flex: 1;
  border-bottom: none;
  height: 56px;
}

.user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  outline: none;
}

.name {
  font-size: 14px;
}

.main {
  padding: 0;
  background: #f5f7fa;
}
</style>
