export function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  const pad = n => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export function formatDuration(hours) {
  if (!hours || hours <= 0) return ''
  if (hours < 24) return `已滞留 ${hours} 小时`
  const days = Math.floor(hours / 24)
  const remain = hours % 24
  return remain > 0 ? `已滞留 ${days} 天 ${remain} 小时` : `已滞留 ${days} 天`
}

export function maskPhone(phone) {
  if (!phone || phone.length < 11) return phone || '-'
  return phone.replace(/(\d{3})\d{4}(\d{4})/, '$1****$2')
}
