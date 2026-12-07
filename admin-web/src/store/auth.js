import { reactive } from 'vue'

const TOKEN_KEY = 'game_admin_token'
const PROFILE_KEY = 'game_admin_profile'

function readProfile() {
  try {
    const raw = localStorage.getItem(PROFILE_KEY)
    return raw ? JSON.parse(raw) : null
  } catch (e) {
    return null
  }
}

export const authState = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  profile: readProfile()
})

export function setSession(token, profile) {
  authState.token = token || ''
  authState.profile = profile || null
  if (token) {
    localStorage.setItem(TOKEN_KEY, token)
  } else {
    localStorage.removeItem(TOKEN_KEY)
  }
  if (profile) {
    localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
  } else {
    localStorage.removeItem(PROFILE_KEY)
  }
}

export function setProfile(profile) {
  authState.profile = profile
  if (profile) {
    localStorage.setItem(PROFILE_KEY, JSON.stringify(profile))
  }
}

export function clearSession() {
  setSession('', null)
}

export function hasPermission(code) {
  if (!code) return true
  const permissions = authState.profile?.permissions || []
  return permissions.includes(code) || permissions.includes('*')
}

export function hasAnyPermission(codes) {
  return !codes || codes.length === 0 || codes.some(hasPermission)
}
