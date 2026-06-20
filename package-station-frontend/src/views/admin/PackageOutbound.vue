<template>
  <div class="space-y-4">
    <div class="page-card p-5">
      <h3 class="text-lg font-semibold text-gray-800">出库取件管理</h3>
      <p class="text-sm text-gray-500 mt-1">输入收件人手机号查询待取件包裹，核对信息后确认出库</p>
      <div class="flex gap-3 mt-4 max-w-xl">
        <input v-model="phone" class="form-input flex-1" placeholder="请输入收件人手机号" maxlength="11" @keyup.enter="search" />
        <button class="btn-primary px-6" @click="search">查询待取件</button>
      </div>
    </div>

    <div v-if="searched" class="grid grid-cols-1 md:grid-cols-3 gap-4">
      <div class="page-card p-4 text-center">
        <p class="text-2xl font-bold text-amber-600">{{ list.length }}</p>
        <p class="text-sm text-gray-500">待取件数量</p>
      </div>
      <div class="page-card p-4 text-center">
        <p class="text-2xl font-bold text-primary-700">{{ overdueCount }}</p>
        <p class="text-sm text-gray-500">滞留包裹</p>
      </div>
      <div class="page-card p-4 text-center">
        <p class="text-2xl font-bold text-green-600">{{ pickedToday }}</p>
        <p class="text-sm text-gray-500">今日已出库（全局）</p>
      </div>
    </div>

    <div class="page-card overflow-hidden">
      <div class="px-5 py-3 border-b border-gray-100 bg-gray-50 text-sm text-gray-600">
        {{ searched ? `手机号 ${phone} 的待取件包裹` : '请先输入手机号查询' }}
      </div>
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="table-head">
              <th class="px-4 py-3">运单号</th>
              <th class="px-4 py-3">快递公司</th>
              <th class="px-4 py-3">货架位置</th>
              <th class="px-4 py-3">入库时间</th>
              <th class="px-4 py-3">状态</th>
              <th class="px-4 py-3">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in list" :key="item.id" class="border-t" :class="item.overdue ? 'bg-primary-50' : 'border-gray-100'">
              <td class="px-4 py-3 font-medium">{{ item.trackingNo }}</td>
              <td class="px-4 py-3">{{ item.courierCompanyName }}</td>
              <td class="px-4 py-3 text-primary-700 font-semibold">{{ item.shelfLocation }}</td>
              <td class="px-4 py-3">{{ formatDateTime(item.inboundTime) }}</td>
              <td class="px-4 py-3">
                <span class="tag-pending">待取件</span>
                <span v-if="item.overdue" class="tag-overdue ml-1">滞留</span>
              </td>
              <td class="px-4 py-3">
                <button class="btn-primary text-xs px-3 py-1" @click="doPickup(item)">确认取件</button>
                <button class="btn-secondary text-xs px-3 py-1 ml-2" @click="showDetail(item)">详情</button>
              </td>
            </tr>
            <tr v-if="searched && !list.length">
              <td colspan="6" class="px-4 py-12 text-center text-gray-400">该手机号暂无待取件包裹</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <PackageDetailModal :visible="detailVisible" :pkg="currentPkg" show-pickup @close="detailVisible = false" @pickup="doPickup" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { getPendingPackages } from '@/api/user'
import { adminPickup, getDashboardStats } from '@/api/admin'
import PackageDetailModal from '@/components/PackageDetailModal.vue'
import { formatDateTime } from '@/utils/format'

const phone = ref('')
const list = ref([])
const searched = ref(false)
const detailVisible = ref(false)
const currentPkg = ref(null)
const pickedToday = ref(0)

const overdueCount = computed(() => list.value.filter(i => i.overdue).length)

async function search() {
  if (!phone.value.match(/^1[3-9]\d{9}$/)) {
    alert('请输入正确的手机号')
    return
  }
  try {
    const res = await getPendingPackages(phone.value)
    list.value = res.data
    searched.value = true
  } catch (e) {
    alert(e.message)
  }
}

function showDetail(item) {
  currentPkg.value = item
  detailVisible.value = true
}

async function doPickup(item) {
  if (!confirm(`确认运单 ${item.trackingNo} 出库取件？`)) return
  try {
    await adminPickup(item.id)
    alert('取件成功，已记录出库时间')
    detailVisible.value = false
    search()
    loadStats()
  } catch (e) {
    alert(e.message)
  }
}

async function loadStats() {
  try {
    const res = await getDashboardStats()
    pickedToday.value = res.data.todayOutbound
  } catch (e) { /* ignore */ }
}

onMounted(loadStats)
</script>
