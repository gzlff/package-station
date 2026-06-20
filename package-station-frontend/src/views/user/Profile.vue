<template>
  <div class="space-y-4">
    <div class="page-card p-6">
      <div class="flex items-start gap-5">
        <div class="w-16 h-16 bg-primary-100 flex items-center justify-center text-primary-700 text-2xl font-bold">
          {{ userStore.userInfo?.realName?.charAt(0) }}
        </div>
        <div>
          <h3 class="text-xl font-semibold">{{ userStore.userInfo?.realName }}</h3>
          <p class="text-sm text-gray-500 mt-1">账号：{{ userStore.userInfo?.username }}</p>
          <p class="text-sm text-gray-500">手机：{{ userStore.userInfo?.phone || '未绑定' }}</p>
          <span class="inline-block mt-2 tag-pending">{{ userStore.userInfo?.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
      <div class="page-card p-5">
        <h4 class="font-semibold mb-4">修改密码</h4>
        <form @submit.prevent="handlePassword" class="space-y-3">
          <div><label class="form-label">原密码</label><input v-model="pwdForm.oldPassword" type="password" class="form-input" required /></div>
          <div><label class="form-label">新密码</label><input v-model="pwdForm.newPassword" type="password" class="form-input" required minlength="6" /></div>
          <div><label class="form-label">确认新密码</label><input v-model="pwdForm.confirmPassword" type="password" class="form-input" required /></div>
          <button type="submit" class="btn-primary" :disabled="pwdLoading">{{ pwdLoading ? '提交中...' : '修改密码' }}</button>
        </form>
      </div>

      <div class="page-card p-5">
        <h4 class="font-semibold mb-4">账号信息</h4>
        <dl class="space-y-3 text-sm">
          <div class="flex justify-between py-2 border-b border-gray-100"><dt class="text-gray-500">用户ID</dt><dd>{{ userStore.userInfo?.userId || userStore.userInfo?.id }}</dd></div>
          <div class="flex justify-between py-2 border-b border-gray-100"><dt class="text-gray-500">角色权限</dt><dd>{{ userStore.userInfo?.role === 'ADMIN' ? '管理员（可进入后台）' : '普通用户（前台查件取件）' }}</dd></div>
          <div class="flex justify-between py-2 border-b border-gray-100"><dt class="text-gray-500">绑定手机</dt><dd>{{ userStore.userInfo?.phone || '-' }}</dd></div>
        </dl>
        <router-link v-if="userStore.isAdmin" to="/admin/dashboard" class="btn-primary inline-block mt-4 text-sm">进入管理后台</router-link>
      </div>
    </div>

    <div class="page-card p-5">
      <h4 class="font-semibold mb-3">常见问题</h4>
      <div class="space-y-3 text-sm text-gray-600">
        <details class="border-b border-gray-100 pb-3"><summary class="font-medium text-gray-800 cursor-pointer">查不到包裹怎么办？</summary><p class="mt-2 pl-4">请确认手机号与快递面单一致，仅显示「待取件」状态包裹。如仍查不到请联系驿站工作人员。</p></details>
        <details class="border-b border-gray-100 pb-3"><summary class="font-medium text-gray-800 cursor-pointer">什么是滞留包裹？</summary><p class="mt-2 pl-4">入库超过48小时仍未取件的包裹会被标记为滞留，请尽快前往驿站取件。</p></details>
        <details class="pb-3"><summary class="font-medium text-gray-800 cursor-pointer">可以代他人取件吗？</summary><p class="mt-2 pl-4">可以，查询时使用收件人手机号即可，取件时请携带有效证件。</p></details>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useUserStore } from '@/stores/user'
import { updatePassword } from '@/api/auth'

const userStore = useUserStore()
const pwdLoading = ref(false)
const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

async function handlePassword() {
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    alert('两次输入的新密码不一致')
    return
  }
  pwdLoading.value = true
  try {
    await updatePassword({ oldPassword: pwdForm.oldPassword, newPassword: pwdForm.newPassword })
    alert('密码修改成功，请重新登录')
    userStore.logout()
    window.location.href = '/login'
  } catch (e) {
    alert(e.message)
  } finally {
    pwdLoading.value = false
  }
}
</script>
