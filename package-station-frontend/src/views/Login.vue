<template>
  <div class="min-h-screen flex">
    <div class="hidden lg:flex lg:w-1/2 bg-primary-700 text-white flex-col justify-between p-12">
      <div>
        <div class="flex items-center gap-3 mb-12">
          <svg class="w-10 h-10" viewBox="0 0 32 32" fill="none">
            <path d="M6 12h20v12H6V12z" stroke="currentColor" stroke-width="1.5"/>
            <path d="M6 12l10-5 10 5" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
          </svg>
          <h1 class="text-2xl font-bold">末端驿站包裹管理系统</h1>
        </div>
        <h2 class="text-3xl font-bold leading-snug mb-6">快递物流"最后一百米"<br/>智慧包裹管理方案</h2>
        <ul class="space-y-4 text-primary-100">
          <li class="flex items-center gap-3">
            <svg class="w-5 h-5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M5 13l4 4L19 7"/></svg>
            快速入库登记，支持多图上传
          </li>
          <li class="flex items-center gap-3">
            <svg class="w-5 h-5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M5 13l4 4L19 7"/></svg>
            手机号一键查询待取件包裹
          </li>
          <li class="flex items-center gap-3">
            <svg class="w-5 h-5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M5 13l4 4L19 7"/></svg>
            超48小时自动标记滞留告警
          </li>
          <li class="flex items-center gap-3">
            <svg class="w-5 h-5 shrink-0" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M5 13l4 4L19 7"/></svg>
            管理员/用户双端角色权限
          </li>
        </ul>
      </div>
      <p class="text-primary-200 text-sm">测试账号：admin/123456（管理员） user01/123456（用户）</p>
    </div>

    <div class="flex-1 flex items-center justify-center p-6 bg-gray-50">
      <div class="w-full max-w-md">
        <div class="page-card p-8">
          <h3 class="text-xl font-bold text-gray-800 mb-1">欢迎登录</h3>
          <p class="text-sm text-gray-500 mb-6">请输入账号密码进入系统</p>

          <form @submit.prevent="handleLogin" class="space-y-4">
            <div>
              <label class="form-label">用户名</label>
              <input v-model="form.username" class="form-input" placeholder="请输入用户名" required />
            </div>
            <div>
              <label class="form-label">密码</label>
              <input v-model="form.password" type="password" class="form-input" placeholder="请输入密码" required />
            </div>
            <div v-if="error" class="text-sm text-primary-700 bg-primary-50 px-3 py-2">{{ error }}</div>
            <button type="submit" class="btn-primary w-full py-2.5" :disabled="loading">
              {{ loading ? '登录中...' : '登 录' }}
            </button>
          </form>

          <div class="mt-6 grid grid-cols-2 gap-3 text-xs text-gray-500">
            <div class="bg-gray-50 p-3 border border-gray-100">
              <p class="font-medium text-gray-700 mb-1">管理员</p>
              <p>admin / 123456</p>
            </div>
            <div class="bg-gray-50 p-3 border border-gray-100">
              <p class="font-medium text-gray-700 mb-1">普通用户</p>
              <p>user01 / 123456</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const error = ref('')
const form = reactive({ username: '', password: '' })

async function handleLogin() {
  loading.value = true
  error.value = ''
  try {
    const user = await userStore.login(form)
    router.push(user.role === 'ADMIN' ? '/admin/dashboard' : '/home')
  } catch (e) {
    error.value = e.message
  } finally {
    loading.value = false
  }
}
</script>
