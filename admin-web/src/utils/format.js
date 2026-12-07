const CHANNELS = {
  password: '账号密码',
  wechat_mini: '微信小游戏',
  douyin_mini: '抖音小游戏',
  google: 'Google',
  apple_ios: 'iOS'
}

export function channelLabel(code) {
  return CHANNELS[code] || code || '-'
}

export function formatChannels(scope) {
  if (!scope || scope === '*') return '全渠道'
  return scope.split(',').map((item) => channelLabel(item.trim())).join(' / ')
}

export function formatDateTime(value) {
  if (!value) return '-'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  const pad = (n) => String(n).padStart(2, '0')
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

export function formatNumber(value) {
  if (value === null || value === undefined) return '0'
  return Number(value).toLocaleString('zh-CN')
}

export const announcementTypeMap = {
  1: { label: '公告', type: 'info' },
  2: { label: '活动', type: 'success' },
  3: { label: '维护', type: 'warning' }
}

export const accountStatusMap = {
  0: { label: '禁用', type: 'info' },
  1: { label: '正常', type: 'success' },
  2: { label: '封禁', type: 'danger' }
}

export const pushTypeOptions = [
  { value: 'SYSTEM', label: '系统提示' },
  { value: 'ANNOUNCEMENT', label: '公告' },
  { value: 'WORLD_CHAT', label: '世界频道' }
]

export const privatePushTypeOptions = [
  { value: 'SYSTEM', label: '系统提示' },
  { value: 'MAIL', label: '新邮件' },
  { value: 'PRIVATE_CHAT', label: '私聊' }
]
