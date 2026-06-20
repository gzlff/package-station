<template>
  <nav v-if="total > 0" class="flex items-center justify-between px-4 py-3 border-t border-gray-100 bg-white">
    <div class="text-sm text-gray-600">
      共 <span class="font-semibold text-primary-700">{{ total }}</span> 条，
      第 {{ current }} / {{ totalPages }} 页
    </div>
    <div class="flex items-center gap-2">
      <select
        :value="size"
        class="border border-gray-300 px-2 py-1 text-sm"
        @change="$emit('update:size', Number($event.target.value)); $emit('change')"
      >
        <option v-for="s in pageSizes" :key="s" :value="s">每页 {{ s }} 条</option>
      </select>
      <button class="btn-secondary text-sm px-3 py-1" :disabled="current <= 1" @click="go(current - 1)">上一页</button>
      <button
        v-for="p in visiblePages"
        :key="p"
        class="px-3 py-1 text-sm border transition-colors"
        :class="p === current ? 'bg-primary-600 text-white border-primary-600' : 'bg-white border-gray-300 hover:bg-gray-50'"
        @click="go(p)"
      >
        {{ p }}
      </button>
      <button class="btn-secondary text-sm px-3 py-1" :disabled="current >= totalPages" @click="go(current + 1)">下一页</button>
    </div>
  </nav>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  total: { type: Number, default: 0 },
  current: { type: Number, default: 1 },
  size: { type: Number, default: 10 }
})

const emit = defineEmits(['update:current', 'update:size', 'change'])

const pageSizes = [5, 10, 20, 50]
const totalPages = computed(() => Math.max(1, Math.ceil(props.total / props.size)))

const visiblePages = computed(() => {
  const pages = []
  const total = totalPages.value
  let start = Math.max(1, props.current - 2)
  let end = Math.min(total, start + 4)
  start = Math.max(1, end - 4)
  for (let i = start; i <= end; i++) pages.push(i)
  return pages
})

function go(page) {
  if (page < 1 || page > totalPages.value || page === props.current) return
  emit('update:current', page)
  emit('change')
}
</script>
