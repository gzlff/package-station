<template>
  <div class="space-y-4">
    <div class="page-card p-5 flex flex-wrap gap-3 items-center justify-between">
      <div class="flex gap-3 flex-wrap">
        <input v-model="keyword" class="form-input w-48" placeholder="搜索用户名/姓名/手机" @keyup.enter="search" />
        <select v-model="role" class="form-input w-32">
          <option value="">全部角色</option>
          <option value="ADMIN">管理员</option>
          <option value="USER">普通用户</option>
        </select>
        <button class="btn-primary" @click="search">查询</button>
      </div>
      <button class="btn-primary" @click="openForm()">+ 新增用户</button>
    </div>

    <div class="page-card overflow-hidden">
      <table class="w-full text-sm">
        <thead>
          <tr class="table-head">
            <th class="px-4 py-3">用户名</th>
            <th class="px-4 py-3">姓名</th>
            <th class="px-4 py-3">手机号</th>
            <th class="px-4 py-3">角色</th>
            <th class="px-4 py-3">状态</th>
            <th class="px-4 py-3">注册时间</th>
            <th class="px-4 py-3">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in list" :key="item.id" class="border-t border-gray-100">
            <td class="px-4 py-3">{{ item.username }}</td>
            <td class="px-4 py-3">{{ item.realName }}</td>
            <td class="px-4 py-3">{{ item.phone || '-' }}</td>
            <td class="px-4 py-3">
              <span :class="item.role === 'ADMIN' ? 'tag-overdue' : 'tag-pending'">{{ item.role === 'ADMIN' ? '管理员' : '普通用户' }}</span>
            </td>
            <td class="px-4 py-3">
              <span :class="item.status === 1 ? 'tag-picked' : 'tag-overdue'">{{ item.status === 1 ? '正常' : '禁用' }}</span>
            </td>
            <td class="px-4 py-3">{{ formatDateTime(item.createTime) }}</td>
            <td class="px-4 py-3 whitespace-nowrap">
              <button class="text-primary-600 hover:underline mr-2" @click="openForm(item)">编辑</button>
              <button class="text-amber-600 hover:underline mr-2" @click="toggleStatus(item)">{{ item.status === 1 ? '禁用' : '启用' }}</button>
              <button v-if="item.username !== 'admin'" class="text-gray-500 hover:underline" @click="doDelete(item)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      <Pagination v-model:current="page.current" v-model:size="page.size" :total="page.total" @change="loadData" />
    </div>

    <div v-if="formVisible" class="fixed inset-0 z-50 flex items-center justify-center bg-black/50 p-4">
      <div class="bg-white w-full max-w-md p-6 shadow-xl">
        <h3 class="text-lg font-semibold mb-4">{{ form.id ? '编辑用户' : '新增用户' }}</h3>
        <form @submit.prevent="handleSave" class="space-y-3">
          <div><label class="form-label">用户名</label><input v-model="form.username" class="form-input" required :disabled="!!form.id" /></div>
          <div><label class="form-label">姓名</label><input v-model="form.realName" class="form-input" required /></div>
          <div><label class="form-label">手机号</label><input v-model="form.phone" class="form-input" maxlength="11" /></div>
          <div><label class="form-label">密码{{ form.id ? '（留空不修改）' : '' }}</label><input v-model="form.password" type="password" class="form-input" :required="!form.id" /></div>
          <div><label class="form-label">角色</label>
            <select v-model="form.role" class="form-input" required>
              <option value="USER">普通用户</option>
              <option value="ADMIN">管理员</option>
            </select>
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
import { reactive, ref, onMounted } from 'vue'
import { getUserPage, saveUser, updateUserStatus, deleteUser } from '@/api/admin'
import Pagination from '@/components/Pagination.vue'
import { formatDateTime } from '@/utils/format'

const list = ref([])
const keyword = ref('')
const role = ref('')
const formVisible = ref(false)
const page = reactive({ current: 1, size: 10, total: 0 })
const form = reactive({ id: null, username: '', realName: '', phone: '', password: '', role: 'USER' })

async function loadData() {
  const res = await getUserPage({ keyword: keyword.value, role: role.value, current: page.current, size: page.size })
  list.value = res.data.records
  page.total = res.data.total
}

function search() { page.current = 1; loadData() }

function openForm(item) {
  if (item) {
    Object.assign(form, { id: item.id, username: item.username, realName: item.realName, phone: item.phone, password: '', role: item.role })
  } else {
    Object.assign(form, { id: null, username: '', realName: '', phone: '', password: '', role: 'USER' })
  }
  formVisible.value = true
}

async function handleSave() {
  try {
    await saveUser(form)
    formVisible.value = false
    loadData()
  } catch (e) { alert(e.message) }
}

async function toggleStatus(item) {
  try {
    await updateUserStatus(item.id, item.status === 1 ? 0 : 1)
    loadData()
  } catch (e) { alert(e.message) }
}

async function doDelete(item) {
  if (!confirm(`确定删除用户 ${item.username}？`)) return
  try {
    await deleteUser(item.id)
    loadData()
  } catch (e) { alert(e.message) }
}

onMounted(loadData)
</script>
