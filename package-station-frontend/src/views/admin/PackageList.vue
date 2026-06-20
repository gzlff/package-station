<template>
  <div class="space-y-4">
    <div class="page-card p-5">
      <div class="grid grid-cols-1 md:grid-cols-4 lg:grid-cols-6 gap-3 mb-4">
        <input v-model="query.trackingNo" class="form-input" placeholder="运单号" @keyup.enter="search" />
        <input v-model="query.recipientPhone" class="form-input" placeholder="收件人手机号" @keyup.enter="search" />
        <select v-model="query.status" class="form-input">
          <option :value="null">全部状态</option>
          <option :value="0">待取件</option>
          <option :value="1">已取件</option>
        </select>
        <select v-model="query.courierCompanyId" class="form-input">
          <option :value="null">全部快递</option>
          <option v-for="c in couriers" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
        <input v-model="query.shelfLocation" class="form-input" placeholder="货架位置" />
        <label class="flex items-center gap-2 text-sm px-2">
          <input v-model="query.overdueOnly" type="checkbox" class="accent-primary-600" />
          仅看滞留
        </label>
      </div>
      <div class="flex gap-3">
        <button class="btn-primary" @click="search">查询</button>
        <button class="btn-secondary" @click="reset">重置</button>
        <router-link to="/admin/inbound" class="btn-primary ml-auto">+ 新增入库</router-link>
      </div>
    </div>

    <div class="page-card overflow-hidden">
      <div class="overflow-x-auto">
        <table class="w-full text-sm">
          <thead>
            <tr class="table-head">
              <th class="px-4 py-3">运单号</th>
              <th class="px-4 py-3">快递公司</th>
              <th class="px-4 py-3">收件人</th>
              <th class="px-4 py-3">手机号</th>
              <th class="px-4 py-3">货架</th>
              <th class="px-4 py-3">状态</th>
              <th class="px-4 py-3">入库时间</th>
              <th class="px-4 py-3">出库时间</th>
              <th class="px-4 py-3">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr
              v-for="item in list"
              :key="item.id"
              class="border-t border-gray-100 hover:bg-gray-50"
              :class="{ 'bg-primary-50': item.overdue }"
            >
              <td class="px-4 py-3 font-medium">{{ item.trackingNo }}</td>
              <td class="px-4 py-3">{{ item.courierCompanyName }}</td>
              <td class="px-4 py-3">{{ item.recipientName }}</td>
              <td class="px-4 py-3">{{ item.recipientPhone }}</td>
              <td class="px-4 py-3">{{ item.shelfLocation }}</td>
              <td class="px-4 py-3">
                <span :class="item.status === 1 ? 'tag-picked' : 'tag-pending'">{{ item.status === 1 ? '已取件' : '待取件' }}</span>
                <span v-if="item.overdue" class="tag-overdue ml-1">滞留 {{ formatDuration(item.overdueHours) }}</span>
              </td>
              <td class="px-4 py-3">{{ formatDateTime(item.inboundTime) }}</td>
              <td class="px-4 py-3">{{ formatDateTime(item.outboundTime) }}</td>
              <td class="px-4 py-3 whitespace-nowrap">
                <button class="text-primary-600 hover:underline mr-2" @click="showDetail(item)">详情</button>
                <button v-if="item.status === 0" class="text-green-600 hover:underline mr-2" @click="doPickup(item)">取件</button>
                <button class="text-gray-500 hover:underline" @click="doDelete(item)">删除</button>
              </td>
            </tr>
            <tr v-if="!list.length">
              <td colspan="9" class="px-4 py-12 text-center text-gray-400">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
      <Pagination v-model:current="page.current" v-model:size="page.size" :total="page.total" @change="loadData" />
    </div>

    <PackageDetailModal :visible="detailVisible" :pkg="currentPkg" @close="detailVisible = false" />
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { getPackagePage, adminPickup, deletePackage } from '@/api/admin'
import { getCouriers } from '@/api/auth'
import Pagination from '@/components/Pagination.vue'
import PackageDetailModal from '@/components/PackageDetailModal.vue'
import { formatDateTime, formatDuration } from '@/utils/format'

const route = useRoute()
const list = ref([])
const couriers = ref([])
const detailVisible = ref(false)
const currentPkg = ref(null)

const query = reactive({
  trackingNo: '', recipientPhone: '', status: null,
  courierCompanyId: null, shelfLocation: '', overdueOnly: route.query.overdue === '1'
})

const page = reactive({ current: 1, size: 10, total: 0 })

async function loadData() {
  try {
    const params = {
      ...query,
      current: page.current,
      size: page.size,
      overdueOnly: query.overdueOnly || undefined
    }
    if (params.status === null) delete params.status
    if (!params.courierCompanyId) delete params.courierCompanyId
    const res = await getPackagePage(params)
    list.value = res.data.records
    page.total = res.data.total
  } catch (e) {
    alert(e.message)
  }
}

function search() {
  page.current = 1
  loadData()
}

function reset() {
  Object.assign(query, { trackingNo: '', recipientPhone: '', status: null, courierCompanyId: null, shelfLocation: '', overdueOnly: false })
  search()
}

function showDetail(item) {
  currentPkg.value = item
  detailVisible.value = true
}

async function doPickup(item) {
  if (!confirm(`确认运单 ${item.trackingNo} 已取件？`)) return
  try {
    await adminPickup(item.id)
    alert('取件成功')
    loadData()
  } catch (e) {
    alert(e.message)
  }
}

async function doDelete(item) {
  if (!confirm(`确定删除运单 ${item.trackingNo}？此操作不可恢复`)) return
  try {
    await deletePackage(item.id)
    loadData()
  } catch (e) {
    alert(e.message)
  }
}

onMounted(async () => {
  try {
    const res = await getCouriers()
    couriers.value = res.data
  } catch (e) { /* ignore */ }
  loadData()
})
</script>
