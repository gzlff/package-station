<template>
  <div class="space-y-6">
    <div class="bg-primary-700 text-white p-8 relative overflow-hidden">
      <div class="relative z-10">
        <h2 class="text-2xl font-bold mb-2">{{ greeting }}，{{ userStore.userInfo?.realName }}！</h2>
        <p class="text-primary-100">欢迎使用末端驿站包裹自助服务，输入手机号即可查询待取件包裹</p>
        <div class="mt-6 flex flex-wrap gap-3">
          <router-link to="/query" class="bg-white text-primary-700 px-6 py-2.5 font-medium hover:bg-primary-50 transition-colors">立即查件</router-link>
          <router-link to="/history" class="border border-white text-white px-6 py-2.5 hover:bg-primary-600 transition-colors">取件记录</router-link>
        </div>
      </div>
      <svg class="absolute right-4 bottom-0 w-40 h-40 text-primary-600 opacity-30" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="0.5">
        <path d="M21 8v12H3V8M1 5h22v3H1z"/>
      </svg>
    </div>

    <div v-if="pendingList.length" class="page-card p-5 border-l-4 border-primary-600">
      <div class="flex items-center justify-between mb-4">
        <h3 class="font-semibold text-primary-800">您有 {{ pendingList.length }} 件待取包裹</h3>
        <router-link to="/query" class="text-primary-600 text-sm hover:underline">查看全部 →</router-link>
      </div>
      <div class="grid grid-cols-1 md:grid-cols-2 gap-3">
        <div v-for="item in pendingList.slice(0, 4)" :key="item.id" class="flex items-center gap-4 p-4 bg-gray-50 border border-gray-100" :class="{ 'bg-primary-50 border-primary-200': item.overdue }">
          <div class="flex-1">
            <p class="font-medium">{{ item.courierCompanyName }} · {{ item.trackingNo }}</p>
            <p class="text-sm text-gray-500 mt-1">货架位置：<span class="text-primary-700 font-semibold">{{ item.shelfLocation }}</span></p>
            <p class="text-xs text-gray-400 mt-1">入库：{{ formatDateTime(item.inboundTime) }}</p>
          </div>
          <span v-if="item.overdue" class="tag-overdue">滞留</span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <div class="page-card p-6 text-center hover:shadow-md transition-shadow">
        <svg class="w-10 h-10 mx-auto text-primary-600 mb-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M21 21l-4.35-4.35M11 18a7 7 0 100-14 7 7 0 000 14z"/></svg>
        <h4 class="font-semibold mb-1">手机号查件</h4>
        <p class="text-sm text-gray-500 mb-3">输入收件手机号，一键查看所有待取件</p>
        <router-link to="/query" class="text-primary-600 text-sm hover:underline">去查询 →</router-link>
      </div>
      <div class="page-card p-6 text-center hover:shadow-md transition-shadow">
        <svg class="w-10 h-10 mx-auto text-green-600 mb-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M5 13l4 4L19 7"/></svg>
        <h4 class="font-semibold mb-1">自助取件</h4>
        <p class="text-sm text-gray-500 mb-3">核对包裹信息后在线确认取件</p>
        <router-link to="/query" class="text-primary-600 text-sm hover:underline">去取件 →</router-link>
      </div>
      <div class="page-card p-6 text-center hover:shadow-md transition-shadow">
        <svg class="w-10 h-10 mx-auto text-amber-600 mb-3" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 8v4l3 3M12 22a10 10 0 100-20 10 10 0 000 20z"/></svg>
        <h4 class="font-semibold mb-1">取件记录</h4>
        <p class="text-sm text-gray-500 mb-3">查看历史已取件包裹及出库时间</p>
        <router-link to="/history" class="text-primary-600 text-sm hover:underline">查看记录 →</router-link>
      </div>
    </div>

    <div class="page-card p-6">
      <h3 class="font-semibold mb-4">驿站服务指南</h3>
      <div class="grid grid-cols-1 md:grid-cols-2 gap-6 text-sm text-gray-600">
        <div>
          <p class="font-medium text-gray-800 mb-2">取件流程</p>
          <ol class="list-decimal list-inside space-y-1">
            <li>收到取件短信后，携带手机前往驿站</li>
            <li>在「包裹查询」输入手机号查看货架位置</li>
            <li>找到对应货架取出包裹</li>
            <li>点击「确认取件」完成出库登记</li>
          </ol>
        </div>
        <div>
          <p class="font-medium text-gray-800 mb-2">注意事项</p>
          <ul class="space-y-1">
            <li>· 包裹免费保管48小时，逾期请尽快取件</li>
            <li>· 取件时请核对运单号与收件人信息</li>
            <li>· 如有问题请联系驿站工作人员</li>
            <li>· 营业时间：08:00 - 22:00</li>
          </ul>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getPendingPackages } from '@/api/user'
import { formatDateTime } from '@/utils/format'

const userStore = useUserStore()
const pendingList = ref([])

const greeting = computed(() => {
  const h = new Date().getHours()
  if (h < 12) return '早上好'
  if (h < 18) return '下午好'
  return '晚上好'
})

onMounted(async () => {
  const phone = userStore.userInfo?.phone
  if (phone) {
    try {
      const res = await getPendingPackages(phone)
      pendingList.value = res.data
    } catch (e) { /* ignore */ }
  }
})
</script>
