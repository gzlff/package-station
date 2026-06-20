<template>
  <div class="space-y-6">
    <div v-if="stats.overduePackages > 0" class="bg-primary-600 text-white px-5 py-4 flex items-center gap-3">
      <svg class="w-6 h-6 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
      </svg>
      <div>
        <p class="font-semibold">滞留告警：当前有 {{ stats.overduePackages }} 件包裹超过48小时未取件</p>
        <router-link to="/admin/packages?overdue=1" class="text-primary-100 text-sm underline">立即查看滞留包裹 →</router-link>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-4 gap-4">
      <StatCard title="包裹总量" :value="stats.totalPackages" desc="系统累计登记包裹数">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M21 8v12H3V8M1 5h22v3H1zM10 12h4"/></svg>
        </template>
      </StatCard>
      <StatCard title="待取件" :value="stats.pendingPackages" desc="当前驿站存放中" value-class="text-amber-600">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M12 8v4l3 3M12 22a10 10 0 100-20 10 10 0 000 20z"/></svg>
        </template>
      </StatCard>
      <StatCard title="已取件" :value="stats.pickedPackages" desc="已完成出库交付" value-class="text-green-600">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M5 13l4 4L19 7"/></svg>
        </template>
      </StatCard>
      <StatCard title="滞留包裹" :value="stats.overduePackages" desc="入库超过48小时" value-class="text-primary-700">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M12 9v4m0 4h.01"/></svg>
        </template>
      </StatCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-4">
      <StatCard title="今日入库" :value="stats.todayInbound" desc="当日新到包裹">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M12 4v12m0 0l-4-4m4 4l4-4"/></svg>
        </template>
      </StatCard>
      <StatCard title="今日出库" :value="stats.todayOutbound" desc="当日完成取件">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M12 20V8m0 0l4 4m-4-4l-4 4"/></svg>
        </template>
      </StatCard>
      <StatCard title="注册用户" :value="stats.totalUsers" :desc="`合作快递 ${stats.courierCount} 家`">
        <template #icon>
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" class="w-6 h-6"><path d="M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2"/><path d="M9 11a4 4 0 100-8 4 4 0 000 8z"/></svg>
        </template>
      </StatCard>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-4">
      <div class="page-card p-5">
        <h3 class="font-semibold text-gray-800 mb-4">快捷操作</h3>
        <div class="grid grid-cols-2 gap-3">
          <router-link to="/admin/inbound" class="flex items-center gap-3 p-4 bg-primary-50 hover:bg-primary-100 transition-colors">
            <svg class="w-8 h-8 text-primary-700" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 4v12m0 0l-4-4m4 4l4-4M4 20h16"/></svg>
            <div><p class="font-medium">包裹入库</p><p class="text-xs text-gray-500">登记新到包裹</p></div>
          </router-link>
          <router-link to="/admin/outbound" class="flex items-center gap-3 p-4 bg-green-50 hover:bg-green-100 transition-colors">
            <svg class="w-8 h-8 text-green-700" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 20V8m0 0l4 4m-4-4l-4 4"/></svg>
            <div><p class="font-medium">出库取件</p><p class="text-xs text-gray-500">确认用户取件</p></div>
          </router-link>
          <router-link to="/admin/packages?overdue=1" class="flex items-center gap-3 p-4 bg-red-50 hover:bg-red-100 transition-colors">
            <svg class="w-8 h-8 text-primary-700" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M12 9v4m0 4h.01"/></svg>
            <div><p class="font-medium">滞留处理</p><p class="text-xs text-gray-500">查看逾期包裹</p></div>
          </router-link>
          <router-link to="/admin/users" class="flex items-center gap-3 p-4 bg-gray-50 hover:bg-gray-100 transition-colors">
            <svg class="w-8 h-8 text-gray-700" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5"><path d="M16 21v-2a4 4 0 00-4-4H6a4 4 0 00-4 4v2"/><path d="M12 11a4 4 0 100-8 4 4 0 000 8z"/></svg>
            <div><p class="font-medium">用户管理</p><p class="text-xs text-gray-500">账号权限维护</p></div>
          </router-link>
        </div>
      </div>

      <div class="page-card p-5">
        <h3 class="font-semibold text-gray-800 mb-4">业务说明</h3>
        <div class="space-y-3 text-sm text-gray-600">
          <p><span class="font-medium text-gray-800">入库流程：</span>扫描/录入运单号 → 填写收件信息 → 分配货架 → 上传包裹照片 → 提交入库</p>
          <p><span class="font-medium text-gray-800">出库流程：</span>用户凭手机号查询 → 核对身份 → 确认取件 → 系统记录出库时间</p>
          <p><span class="font-medium text-gray-800">滞留规则：</span>入库超过48小时仍未取件的包裹，系统自动标记为"滞留"并高亮显示</p>
          <p><span class="font-medium text-gray-800">货架规范：</span>格式如 A-01-03，A区第1列第3层，便于快速定位</p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import { getDashboardStats } from '@/api/admin'
import StatCard from '@/components/StatCard.vue'

const stats = reactive({
  totalPackages: 0, pendingPackages: 0, pickedPackages: 0, overduePackages: 0,
  todayInbound: 0, todayOutbound: 0, totalUsers: 0, courierCount: 0
})

onMounted(async () => {
  try {
    const res = await getDashboardStats()
    Object.assign(stats, res.data)
  } catch (e) {
    alert(e.message)
  }
})
</script>
