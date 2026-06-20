<template>
  <div class="min-h-screen flex bg-gray-100">
    <aside class="w-60 bg-primary-800 text-white flex flex-col shrink-0">
      <div class="px-5 py-6 border-b border-primary-700">
        <div class="flex items-center gap-3">
          <svg class="w-8 h-8 text-white" viewBox="0 0 32 32" fill="none">
            <path d="M6 12h20v12H6V12z" stroke="currentColor" stroke-width="1.5"/>
            <path d="M6 12l10-5 10 5" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
          </svg>
          <div>
            <h1 class="font-bold text-base leading-tight">末端驿站</h1>
            <p class="text-xs text-primary-200">管理后台</p>
          </div>
        </div>
      </div>

      <nav class="flex-1 py-4 overflow-y-auto">
        <router-link
          v-for="item in menus"
          :key="item.path"
          :to="item.path"
          class="flex items-center gap-3 px-5 py-3 text-sm transition-colors border-l-4 border-transparent hover:bg-primary-700/60"
          :class="{ 'bg-primary-700 border-white text-white': isActive(item.path) }"
        >
          <span v-html="item.icon" class="w-5 h-5 shrink-0"></span>
          <span>{{ item.title }}</span>
          <span v-if="item.badge" class="ml-auto bg-primary-500 text-xs px-1.5">{{ item.badge }}</span>
        </router-link>
      </nav>

      <div class="px-5 py-4 border-t border-primary-700 text-sm">
        <p class="font-medium">{{ userStore.userInfo?.realName }}</p>
        <p class="text-primary-200 text-xs mt-1">{{ userStore.userInfo?.username }}</p>
        <button class="mt-3 w-full text-left text-primary-200 hover:text-white text-xs" @click="handleLogout">退出登录</button>
      </div>
    </aside>

    <div class="flex-1 flex flex-col min-w-0">
      <header class="bg-white border-b border-gray-200 px-6 py-4 flex items-center justify-between">
        <div>
          <h2 class="text-lg font-semibold text-gray-800">{{ currentTitle }}</h2>
          <p class="text-xs text-gray-400 mt-0.5">末端驿站包裹管理系统 · 管理员工作台</p>
        </div>
        <div class="flex items-center gap-4 text-sm">
          <router-link to="/home" class="text-primary-600 hover:text-primary-800">切换用户前台</router-link>
          <span class="text-gray-400">{{ nowTime }}</span>
        </div>
      </header>
      <main class="flex-1 p-6 overflow-auto">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { getDashboardStats } from '@/api/admin'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const overdueCount = ref(0)
const nowTime = ref('')
let timer = null

const menus = computed(() => [
  { path: '/admin/dashboard', title: '数据概览', icon: iconDashboard },
  { path: '/admin/inbound', title: '包裹入库', icon: iconInbound },
  { path: '/admin/packages', title: '包裹列表', icon: iconList, badge: overdueCount.value || null },
  { path: '/admin/outbound', title: '出库管理', icon: iconOutbound },
  { path: '/admin/users', title: '用户管理', icon: iconUser },
  { path: '/admin/couriers', title: '快递公司', icon: iconCourier },
  { path: '/admin/logs', title: '操作日志', icon: iconLog }
])

const currentTitle = computed(() => route.meta.title || '管理后台')

const iconDashboard = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/></svg>'
const iconInbound = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 4v12m0 0l-4-4m4 4l4-4M4 20h16"/></svg>'
const iconList = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M4 6h16M4 12h16M4 18h10"/></svg>'
const iconOutbound = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 20V8m0 0l4 4m-4-4l-4 4M4 4h16"/></svg>'
const iconUser = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M16 19v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/><path d="M12 11a4 4 0 100-8 4 4 0 000 8z"/></svg>'
const iconCourier = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M3 13h11v8H3zM14 9h7v12h-7zM3 9l4-5h4l4 5"/></svg>'
const iconLog = '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2"/><rect x="9" y="3" width="6" height="4"/><path d="M9 12h6M9 16h6"/></svg>'

function isActive(path) {
  return route.path === path || route.path.startsWith(path + '/')
}

function updateTime() {
  const d = new Date()
  nowTime.value = d.toLocaleString('zh-CN')
}

async function loadOverdue() {
  try {
    const res = await getDashboardStats()
    overdueCount.value = res.data.overduePackages
  } catch (e) { /* ignore */ }
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
  loadOverdue()
})

onUnmounted(() => clearInterval(timer))
</script>
