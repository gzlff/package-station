<template>
  <div>
    <div
      class="border-2 border-dashed border-gray-300 bg-gray-50 p-6 text-center hover:border-primary-400 transition-colors cursor-pointer"
      @click="triggerSelect"
      @dragover.prevent
      @drop.prevent="onDrop"
    >
      <svg class="w-10 h-10 mx-auto text-primary-600 mb-2" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <path d="M12 16V4m0 0l-4 4m4-4l4 4M4 20h16" stroke-linecap="round" stroke-linejoin="round"/>
      </svg>
      <p class="text-sm text-gray-600">点击或拖拽上传图片，支持多张（jpg/png/gif/webp）</p>
      <p class="text-xs text-gray-400 mt-1">单张不超过 10MB</p>
      <input ref="fileInput" type="file" accept="image/*" multiple class="hidden" @change="onSelect" />
    </div>

    <div v-if="uploading" class="mt-3 text-sm text-primary-700">正在上传...</div>

    <div v-if="modelValue.length" class="mt-4 grid grid-cols-2 md:grid-cols-4 gap-3">
      <div v-for="(url, index) in modelValue" :key="url + index" class="relative group">
        <img :src="url" class="w-full h-28 object-cover border border-gray-200" alt="包裹图片" />
        <button
          type="button"
          class="absolute top-1 right-1 bg-primary-700 text-white text-xs px-2 py-0.5 opacity-0 group-hover:opacity-100 transition-opacity"
          @click="remove(index)"
        >
          删除
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { uploadFiles } from '@/api/auth'

const props = defineProps({
  modelValue: { type: Array, default: () => [] }
})

const emit = defineEmits(['update:modelValue'])
const fileInput = ref(null)
const uploading = ref(false)

function triggerSelect() {
  fileInput.value?.click()
}

async function handleFiles(files) {
  if (!files?.length) return
  uploading.value = true
  try {
    const res = await uploadFiles(Array.from(files))
    emit('update:modelValue', [...props.modelValue, ...res.data.urls])
  } catch (e) {
    alert(e.message)
  } finally {
    uploading.value = false
  }
}

function onSelect(e) {
  handleFiles(e.target.files)
  e.target.value = ''
}

function onDrop(e) {
  handleFiles(e.dataTransfer.files)
}

function remove(index) {
  const list = [...props.modelValue]
  list.splice(index, 1)
  emit('update:modelValue', list)
}
</script>
