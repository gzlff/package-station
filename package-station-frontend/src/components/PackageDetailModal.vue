<template>
  <div v-if="visible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4" @click.self="$emit('close')">
    <div class="bg-white w-full max-w-2xl max-h-[90vh] overflow-y-auto shadow-xl">
      <div class="flex items-center justify-between px-6 py-4 border-b border-gray-100 bg-primary-50">
        <h3 class="text-lg font-semibold text-primary-800">包裹详情</h3>
        <button class="text-gray-500 hover:text-primary-700" @click="$emit('close')">
          <svg class="w-5 h-5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M6 18L18 6M6 6l12 12" stroke-linecap="round"/>
          </svg>
        </button>
      </div>
      <div v-if="pkg" class="p-6 space-y-4">
        <div class="grid grid-cols-2 gap-4 text-sm">
          <div><span class="text-gray-500">运单号：</span>{{ pkg.trackingNo }}</div>
          <div><span class="text-gray-500">快递公司：</span>{{ pkg.courierCompanyName }}</div>
          <div><span class="text-gray-500">收件人：</span>{{ pkg.recipientName || '-' }}</div>
          <div><span class="text-gray-500">手机号：</span>{{ pkg.recipientPhone }}</div>
          <div><span class="text-gray-500">货架位置：</span>{{ pkg.shelfLocation }}</div>
          <div>
            <span class="text-gray-500">状态：</span>
            <span :class="pkg.status === 1 ? 'tag-picked' : 'tag-pending'">{{ pkg.status === 1 ? '已取件' : '待取件' }}</span>
            <span v-if="pkg.overdue" class="tag-overdue ml-2">滞留</span>
          </div>
          <div><span class="text-gray-500">入库时间：</span>{{ formatDateTime(pkg.inboundTime) }}</div>
          <div><span class="text-gray-500">出库时间：</span>{{ formatDateTime(pkg.outboundTime) }}</div>
          <div><span class="text-gray-500">操作员：</span>{{ pkg.operatorName || '-' }}</div>
          <div v-if="pkg.overdue"><span class="text-gray-500">滞留时长：</span>{{ formatDuration(pkg.overdueHours) }}</div>
        </div>
        <div v-if="pkg.remark" class="text-sm"><span class="text-gray-500">备注：</span>{{ pkg.remark }}</div>
        <div v-if="pkg.imageUrls?.length">
          <p class="text-sm text-gray-500 mb-2">包裹图片</p>
          <div class="grid grid-cols-3 gap-2">
            <img v-for="(img, i) in pkg.imageUrls" :key="i" :src="img" class="w-full h-24 object-cover border border-gray-200" alt="" />
          </div>
        </div>
        <div v-if="showPickup && pkg.status === 0" class="pt-4 border-t flex justify-end gap-3">
          <button class="btn-secondary" @click="$emit('close')">关闭</button>
          <button class="btn-primary" @click="$emit('pickup', pkg)">确认取件</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { formatDateTime, formatDuration } from '@/utils/format'

defineProps({
  visible: Boolean,
  pkg: Object,
  showPickup: { type: Boolean, default: false }
})

defineEmits(['close', 'pickup'])
</script>
