<template>
  <div class="space-y-4">
    <div class="page-card p-5">
      <h3 class="font-semibold">取件记录</h3>
      <p class="text-sm text-gray-500 mt-1">查看已取件包裹的历史记录及出库时间</p>
      <div class="flex gap-3 mt-4 max-w-lg">
        <input v-model="phone" class="form-input flex-1" placeholder="请输入手机号" maxlength="11" @keyup.enter="search" />
        <button class="btn-primary px-6" @click="search">查询</button>
      </div>
    </div>

    <div class="page-card overflow-hidden">
      <table class="w-full text-sm">
        <thead>
          <tr class="table-head">
            <th class="px-4 py-3">运单号</th>
            <th class="px-4 py-3">快递公司</th>
            <th class="px-4 py-3">货架位置</th>
            <th class="px-4 py-3">入库时间</th>
            <th class="px-4 py-3">出库时间</th>
            <th class="px-4 py-3">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id" class="border-t border-gray-100">
            <td class="px-4 py-3">{{ item.trackingNo }}</td>
            <td class="px-4 py-3">{{ item.courierCompanyName }}</td>
            <td class="px-4 py-3">{{ item.shelfLocation }}</td>
            <td class="px-4 py-3">{{ formatDateTime(item.inboundTime) }}</td>
            <td class="px-4 py-3 text-green-700">{{ formatDateTime(item.outboundTime) }}</td>
            <td class="px-4 py-3"><button class="text-primary-600 hover:underline" @click="showDetail(item)">详情</button></td>
          </tr>
          <tr v-if="searched && !list.length">
            <td colspan="6" class="px-4 py-12 text-center text-gray-400">暂无取件记录</td>
          </tr>
        </tbody>
      </table>
      <Pagination v-if="searched" v-model:current="page.current" v-model:size="page.size" :total="page.total" @change="loadData" />
    </div>

    <PackageDetailModal :visible="detailVisible" :pkg="currentPkg" @close="detailVisible = false" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getHistoryPackages } from '@/api/user'
import Pagination from '@/components/Pagination.vue'
import PackageDetailModal from '@/components/PackageDetailModal.vue'
import { formatDateTime } from '@/utils/format'

const userStore = useUserStore()
const phone = ref(userStore.userInfo?.phone || '')
const list = ref([])
const searched = ref(false)
const detailVisible = ref(false)
const currentPkg = ref(null)
const page = reactive({ current: 1, size: 10, total: 0 })

async function loadData() {
  if (!phone.value) return
  const res = await getHistoryPackages({ phone: phone.value, current: page.current, size: page.size })
  list.value = res.data.records
  page.total = res.data.total
}

function search() {
  if (!phone.value.match(/^1[3-9]\d{9}$/)) {
    alert('请输入正确的手机号')
    return
  }
  page.current = 1
  searched.value = true
  loadData()
}

function showDetail(item) {
  currentPkg.value = item
  detailVisible.value = true
}

onMounted(() => {
  if (phone.value) search()
})
</script>
