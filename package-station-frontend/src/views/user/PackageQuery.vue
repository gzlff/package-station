<template>
  <div class="space-y-4">
    <div class="page-card p-6">
      <h3 class="text-lg font-semibold text-gray-800">包裹查询</h3>
      <p class="text-sm text-gray-500 mt-1">输入收件人手机号，查询所有「待取件」状态的包裹</p>
      <div class="flex gap-3 mt-4 max-w-lg">
        <input v-model="phone" class="form-input flex-1" placeholder="请输入11位手机号" maxlength="11" @keyup.enter="search" />
        <button class="btn-primary px-8" :disabled="loading" @click="search">{{ loading ? '查询中...' : '查询' }}</button>
      </div>
      <p v-if="userStore.userInfo?.phone" class="text-xs text-gray-400 mt-2">
        快捷查询：<button class="text-primary-600 hover:underline" @click="phone = userStore.userInfo.phone; search()">{{ maskPhone(userStore.userInfo.phone) }}（我的手机号）</button>
      </p>
    </div>

    <div v-if="searched" class="space-y-3">
      <div class="flex items-center justify-between">
        <p class="text-sm text-gray-600">
          共找到 <span class="font-bold text-primary-700">{{ list.length }}</span> 件待取包裹
          <span v-if="overdueCount" class="text-primary-600 ml-2">（{{ overdueCount }} 件滞留）</span>
        </p>
      </div>

      <div v-for="item in list" :key="item.id" class="page-card p-5 flex flex-col md:flex-row gap-4" :class="{ 'border-l-4 border-primary-600 bg-primary-50': item.overdue }">
        <div v-if="item.imageUrls?.length" class="flex gap-2 shrink-0">
          <img v-for="(img, i) in item.imageUrls.slice(0, 2)" :key="i" :src="img" class="w-20 h-20 object-cover border border-gray-200" alt="" />
        </div>
        <div class="flex-1 grid grid-cols-2 md:grid-cols-4 gap-3 text-sm">
          <div><p class="text-gray-400 text-xs">运单号</p><p class="font-medium">{{ item.trackingNo }}</p></div>
          <div><p class="text-gray-400 text-xs">快递公司</p><p>{{ item.courierCompanyName }}</p></div>
          <div><p class="text-gray-400 text-xs">货架位置</p><p class="text-primary-700 font-bold text-lg">{{ item.shelfLocation }}</p></div>
          <div><p class="text-gray-400 text-xs">入库时间</p><p>{{ formatDateTime(item.inboundTime) }}</p></div>
        </div>
        <div class="flex flex-col items-end justify-center gap-2 shrink-0">
          <span v-if="item.overdue" class="tag-overdue">滞留 {{ formatDuration(item.overdueHours) }}</span>
          <span v-else class="tag-pending">待取件</span>
          <div class="flex gap-2">
            <button class="btn-secondary text-xs px-3 py-1" @click="showDetail(item)">详情</button>
            <button class="btn-primary text-xs px-3 py-1" @click="doPickup(item)">确认取件</button>
          </div>
        </div>
      </div>

      <div v-if="!list.length" class="page-card p-12 text-center text-gray-400">
        <svg class="w-16 h-16 mx-auto mb-4 text-gray-300" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1"><path d="M21 8v12H3V8M1 5h22v3H1z"/></svg>
        <p>该手机号暂无待取件包裹</p>
      </div>
    </div>

    <PackageDetailModal :visible="detailVisible" :pkg="currentPkg" show-pickup @close="detailVisible = false" @pickup="doPickup" />
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useUserStore } from '@/stores/user'
import { getPendingPackages, userPickup } from '@/api/user'
import PackageDetailModal from '@/components/PackageDetailModal.vue'
import { formatDateTime, formatDuration, maskPhone } from '@/utils/format'

const userStore = useUserStore()
const phone = ref(userStore.userInfo?.phone || '')
const list = ref([])
const searched = ref(false)
const loading = ref(false)
const detailVisible = ref(false)
const currentPkg = ref(null)

const overdueCount = computed(() => list.value.filter(i => i.overdue).length)

async function search() {
  if (!phone.value.match(/^1[3-9]\d{9}$/)) {
    alert('请输入正确的手机号')
    return
  }
  loading.value = true
  try {
    const res = await getPendingPackages(phone.value)
    list.value = res.data
    searched.value = true
  } catch (e) {
    alert(e.message)
  } finally {
    loading.value = false
  }
}

function showDetail(item) {
  currentPkg.value = item
  detailVisible.value = true
}

async function doPickup(item) {
  if (!confirm(`确认取走运单 ${item.trackingNo} 的包裹？`)) return
  try {
    await userPickup(item.id)
    alert('取件成功！感谢使用')
    detailVisible.value = false
    search()
  } catch (e) {
    alert(e.message)
  }
}
</script>
