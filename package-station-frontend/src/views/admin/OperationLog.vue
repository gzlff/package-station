<template>
  <div class="space-y-4">
    <div class="page-card p-5 flex gap-3">
      <input v-model="keyword" class="form-input max-w-xs" placeholder="搜索操作人/模块/内容" @keyup.enter="search" />
      <button class="btn-primary" @click="search">查询</button>
    </div>

    <div class="page-card overflow-hidden">
      <table class="w-full text-sm">
        <thead>
          <tr class="table-head">
            <th class="px-4 py-3">时间</th>
            <th class="px-4 py-3">操作人</th>
            <th class="px-4 py-3">模块</th>
            <th class="px-4 py-3">动作</th>
            <th class="px-4 py-3">详情</th>
            <th class="px-4 py-3">IP</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id" class="border-t border-gray-100 hover:bg-gray-50">
            <td class="px-4 py-3 whitespace-nowrap">{{ formatDateTime(item.createTime) }}</td>
            <td class="px-4 py-3">{{ item.userName }}</td>
            <td class="px-4 py-3">{{ item.module }}</td>
            <td class="px-4 py-3">{{ item.action }}</td>
            <td class="px-4 py-3 max-w-md truncate">{{ item.content }}</td>
            <td class="px-4 py-3">{{ item.ip }}</td>
          </tr>
          <tr v-if="!list.length">
            <td colspan="6" class="px-4 py-12 text-center text-gray-400">暂无日志</td>
          </tr>
        </tbody>
      </table>
      <Pagination v-model:current="page.current" v-model:size="page.size" :total="page.total" @change="loadData" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getLogPage } from '@/api/admin'
import Pagination from '@/components/Pagination.vue'
import { formatDateTime } from '@/utils/format'

const keyword = ref('')
const list = ref([])
const page = reactive({ current: 1, size: 10, total: 0 })

async function loadData() {
  const res = await getLogPage({ keyword: keyword.value, current: page.current, size: page.size })
  list.value = res.data.records
  page.total = res.data.total
}

function search() { page.current = 1; loadData() }

onMounted(loadData)
</script>
