<template>
  <div class="space-y-4">
    <div class="page-card p-5 flex justify-between items-center">
      <div>
        <h3 class="font-semibold">快递公司管理</h3>
        <p class="text-sm text-gray-500">维护合作快递公司信息，入库时可选择</p>
      </div>
      <button class="btn-primary" @click="openForm()">+ 添加快递公司</button>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
      <div v-for="item in list" :key="item.id" class="page-card p-5 flex items-start gap-4">
        <div class="w-12 h-12 bg-primary-50 flex items-center justify-center text-primary-700 font-bold text-sm">
          {{ item.code }}
        </div>
        <div class="flex-1">
          <h4 class="font-semibold">{{ item.name }}</h4>
          <p class="text-sm text-gray-500 mt-1">客服：{{ item.contactPhone || '-' }}</p>
          <p class="text-xs mt-2">
            <span :class="item.status === 1 ? 'tag-picked' : 'tag-overdue'">{{ item.status === 1 ? '启用' : '停用' }}</span>
          </p>
          <div class="mt-3 flex gap-2">
            <button class="text-primary-600 text-sm hover:underline" @click="openForm(item)">编辑</button>
            <button class="text-gray-500 text-sm hover:underline" @click="doDelete(item)">删除</button>
          </div>
        </div>
      </div>
    </div>

    <div v-if="formVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div class="bg-white w-full max-w-md p-6 shadow-xl">
        <h3 class="text-lg font-semibold mb-4">{{ form.id ? '编辑' : '新增' }}快递公司</h3>
        <form @submit.prevent="handleSave" class="space-y-3">
          <div><label class="form-label">名称</label><input v-model="form.name" class="form-input" required /></div>
          <div><label class="form-label">编码</label><input v-model="form.code" class="form-input" required placeholder="如 SF" /></div>
          <div><label class="form-label">客服电话</label><input v-model="form.contactPhone" class="form-input" /></div>
          <div><label class="form-label">排序</label><input v-model.number="form.sortOrder" type="number" class="form-input" /></div>
          <div><label class="form-label">状态</label>
            <select v-model="form.status" class="form-input"><option :value="1">启用</option><option :value="0">停用</option></select>
          </div>
          <div class="flex gap-3 pt-2">
            <button type="submit" class="btn-primary flex-1">保存</button>
            <button type="button" class="btn-secondary flex-1" @click="formVisible = false">取消</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getAdminCouriers, saveCourier, deleteCourier } from '@/api/admin'

const list = ref([])
const formVisible = ref(false)
const form = reactive({ id: null, name: '', code: '', contactPhone: '', sortOrder: 0, status: 1 })

async function loadData() {
  const res = await getAdminCouriers()
  list.value = res.data
}

function openForm(item) {
  if (item) Object.assign(form, item)
  else Object.assign(form, { id: null, name: '', code: '', contactPhone: '', sortOrder: 0, status: 1 })
  formVisible.value = true
}

async function handleSave() {
  try {
    await saveCourier(form)
    formVisible.value = false
    loadData()
  } catch (e) { alert(e.message) }
}

async function doDelete(item) {
  if (!confirm(`确定删除 ${item.name}？`)) return
  try {
    await deleteCourier(item.id)
    loadData()
  } catch (e) { alert(e.message) }
}

onMounted(loadData)
</script>
