<template>
  <div class="min-h-screen flex flex-col bg-gray-50">
    <header class="bg-primary-700 text-white shadow-md">
      <div class="max-w-7xl mx-auto px-4">
        <div class="flex items-center justify-between h-16">
          <div class="flex items-center gap-3">
            <svg class="w-8 h-8" viewBox="0 0 32 32" fill="none">
              <path d="M6 12h20v12H6V12z" stroke="currentColor" stroke-width="1.5"/>
              <path d="M6 12l10-5 10 5" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
            </svg>
            <div>
              <h1 class="font-bold text-lg leading-tight">末端驿站包裹服务</h1>
              <p class="text-xs text-primary-200">便捷查件 · 快速取件</p>
            </div>
          </div>

          <nav class="hidden md:flex items-center gap-1">
            <router-link
              v-for="item in menus"
              :key="item.path"
              :to="item.path"
              class="px-4 py-2 text-sm transition-colors hover:bg-primary-600"
              :class="{ 'bg-primary-800 font-medium': isActive(item.path) }"
            >
              {{ item.title }}
            </router-link>
          </nav>

          <div class="flex items-center gap-4">
            <router-link v-if="userStore.isAdmin" to="/admin/dashboard" class="text-sm text-primary-100 hover:text-white hidden sm:block">
              进入管理后台
            </router-link>
            <div class="text-sm">
              <span>{{ userStore.userInfo?.realName }}</span>
            </div>
            <button class="text-sm text-primary-200 hover:text-white" @click="handleLogout">退出</button>
          </div>
        </div>

        <nav class="md:hidden flex overflow-x-auto gap-1 pb-2">
          <router-link
            v-for="item in menus"
            :key="item.path"
            :to="item.path"
            class="px-3 py-1.5 text-sm whitespace-nowrap hover:bg-primary-600"
            :class="{ 'bg-primary-800': isActive(item.path) }"
          >
            {{ item.title }}
          </router-link>
        </nav>
      </div>
    </header>

    <main class="flex-1 max-w-7xl w-full mx-auto px-4 py-6">
      <router-view />
    </main>

    <footer class="bg-white border-t border-gray-200 py-4 text-center text-xs text-gray-500">
      末端驿站包裹管理系统 · 服务电话 400-888-6666 · 营业时间 08:00-22:00
    </footer>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const menus = [
  { path: '/home', title: '首页' },
  { path: '/query', title: '包裹查询' },
  { path: '/history', title: '取件记录' },
  { path: '/profile', title: '个人中心' }
]

function isActive(path) {
  return route.path === path
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}
</script>
