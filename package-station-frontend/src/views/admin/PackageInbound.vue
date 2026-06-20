<template>
  <div class="space-y-6">
    <div class="page-card p-6">
      <div class="flex items-center justify-between mb-6">
        <div>
          <h3 class="text-lg font-semibold text-gray-800">包裹入库登记</h3>
          <p class="text-sm text-gray-500 mt-1">录入运单信息并分配货架位置，支持上传多张包裹实拍图</p>
        </div>
        <router-link to="/admin/packages" class="btn-secondary text-sm">查看包裹列表</router-link>
      </div>

      <form @submit.prevent="handleSubmit" class="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div class="space-y-4">
          <div>
            <label class="form-label">运单号 <span class="text-primary-600">*</span></label>
            <input v-model="form.trackingNo" class="form-input" placeholder="扫描或输入运单号" required />
          </div>
          <div>
            <label class="form-label">收件人手机号 <span class="text-primary-600">*</span></label>
            <input v-model="form.recipientPhone" class="form-input" placeholder="11位手机号" maxlength="11" required />
          </div>
          <div>
            <label class="form-label">收件人姓名</label>
            <input v-model="form.recipientName" class="form-input" placeholder="可选，默认收件人" />
          </div>
          <div>
            <label class="form-label">快递公司 <span class="text-primary-600">*</span></label>
            <select v-model="form.courierCompanyId" class="form-input" required>
              <option value="">请选择快递公司</option>
              <option v-for="c in couriers" :key="c.id" :value="c.id">{{ c.name }}（{{ c.code }}）</option>
            </select>
          </div>
          <div>
            <label class="form-label">货架位置 <span class="text-primary-600">*</span></label>
            <input v-model="form.shelfLocation" class="form-input" placeholder="如 A-01-03" required />
            <p class="text-xs text-gray-400 mt-1">常用位置：
              <button v-for="s in quickShelves" :key="s" type="button" class="text-primary-600 hover:underline mr-2" @click="form.shelfLocation = s">{{ s }}</button>
            </p>
          </div>
          <div>
            <label class="form-label">备注信息</label>
            <textarea v-model="form.remark" class="form-input h-20 resize-none" placeholder="如：易碎品、大件、需冷藏等"></textarea>
          </div>
        </div>

        <div class="space-y-4">
          <div>
            <label class="form-label">包裹图片（支持多张）</label>
            <ImageUpload v-model="form.imageUrls" />
          </div>
          <div class="bg-gray-50 p-4 border border-gray-100 text-sm text-gray-600 space-y-2">
            <p class="font-medium text-gray-800">入库须知</p>
            <p>1. 运单号全局唯一，重复入库将被系统拒绝</p>
            <p>2. 手机号用于用户自助查件，请务必核对准确</p>
            <p>3. 入库时间即为滞留计时的起始点</p>
            <p>4. 建议拍摄包裹外观便于纠纷追溯</p>
          </div>
          <div class="flex gap-3 pt-2">
            <button type="submit" class="btn-primary flex-1 py-2.5" :disabled="submitting">{{ submitting ? '提交中...' : '确认入库' }}</button>
            <button type="button" class="btn-secondary py-2.5" @click="resetForm">重置</button>
          </div>
        </div>
      </form>
    </div>

    <div v-if="lastResult" class="page-card p-5 border-l-4 border-green-500">
      <p class="font-medium text-green-800 mb-2">入库成功！</p>
      <div class="grid grid-cols-2 md:grid-cols-4 gap-3 text-sm">
        <div>运单号：{{ lastResult.trackingNo }}</div>
        <div>货架：{{ lastResult.shelfLocation }}</div>
        <div>收件人：{{ lastResult.recipientPhone }}</div>
        <div>入库时间：{{ formatDateTime(lastResult.inboundTime) }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from 'vue'
import { getCouriers } from '@/api/auth'
import { inboundPackage } from '@/api/admin'
import ImageUpload from '@/components/ImageUpload.vue'
import { formatDateTime } from '@/utils/format'

const couriers = ref([])
const submitting = ref(false)
const lastResult = ref(null)
const quickShelves = ['A-01-01', 'A-01-02', 'B-01-01', 'C-01-01']

const defaultForm = () => ({
  trackingNo: '', recipientPhone: '', recipientName: '',
  courierCompanyId: '', shelfLocation: '', remark: '', imageUrls: []
})
const form = reactive(defaultForm())

function resetForm() {
  Object.assign(form, defaultForm())
}

async function handleSubmit() {
  submitting.value = true
  try {
    const res = await inboundPackage({
      ...form,
      courierCompanyId: Number(form.courierCompanyId)
    })
    lastResult.value = res.data
    resetForm()
    alert('包裹入库成功！')
  } catch (e) {
    alert(e.message)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  try {
    const res = await getCouriers()
    couriers.value = res.data
  } catch (e) { /* ignore */ }
})
</script>
