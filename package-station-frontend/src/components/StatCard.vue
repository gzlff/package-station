<template>
  <div class="page-card p-5 flex items-start gap-4">
    <div class="w-12 h-12 flex items-center justify-center" :class="iconBg">
      <slot name="icon" />
    </div>
    <div class="flex-1">
      <p class="text-sm text-gray-500">{{ title }}</p>
      <p class="text-2xl font-bold mt-1" :class="valueClass">{{ value }}</p>
      <p v-if="desc" class="text-xs text-gray-400 mt-2">{{ desc }}</p>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: String,
  value: [String, Number],
  desc: String,
  iconBg: { type: String, default: 'bg-primary-50 text-primary-700' },
  valueClass: { type: String, default: 'text-gray-900' }
})
</script>
