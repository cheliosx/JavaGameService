import http from './http'

export const authApi = {
  login: (data) => http.post('/auth/login', data),
  logout: () => http.post('/auth/logout'),
  profile: () => http.get('/auth/profile'),
  changePassword: (data) => http.put('/auth/password', data)
}

export const dashboardApi = {
  overview: () => http.get('/dashboard')
}

export const announcementApi = {
  list: (params) => http.get('/announcements', { params }),
  create: (data) => http.post('/announcements', data),
  update: (id, data) => http.put(`/announcements/${id}`, data),
  updateStatus: (id, status) => http.post(`/announcements/${id}/status`, null, { params: { status } }),
  remove: (id) => http.delete(`/announcements/${id}`)
}

export const serverApi = {
  list: (params) => http.get('/servers', { params }),
  all: () => http.get('/servers/all'),
  create: (data) => http.post('/servers', data),
  update: (id, data) => http.put(`/servers/${id}`, data),
  remove: (id) => http.delete(`/servers/${id}`)
}

export const accountApi = {
  list: (params) => http.get('/accounts', { params }),
  detail: (id) => http.get(`/accounts/${id}`),
  updateStatus: (id, status) => http.post(`/accounts/${id}/status`, { status })
}

export const playerRoleApi = {
  list: (params) => http.get('/player-roles', { params }),
  update: (id, data) => http.put(`/player-roles/${id}`, data)
}

export const adminUserApi = {
  list: (params) => http.get('/admin-users', { params }),
  create: (data) => http.post('/admin-users', data),
  update: (id, data) => http.put(`/admin-users/${id}`, data),
  remove: (id) => http.delete(`/admin-users/${id}`),
  resetPassword: (id, password) => http.post(`/admin-users/${id}/reset-password`, { password })
}

export const adminRoleApi = {
  list: () => http.get('/admin-roles'),
  permissions: () => http.get('/permissions'),
  updatePermissions: (id, permissionIds) => http.put(`/admin-roles/${id}/permissions`, { permissionIds })
}

export const logApi = {
  list: (params) => http.get('/operation-logs', { params })
}

export const pushApi = {
  global: (data) => http.post('/push/global', data),
  user: (data) => http.post('/push/user', data)
}

export const mailApi = {
  list: (params) => http.get('/mails', { params }),
  send: (data) => http.post('/mails/send', data)
}

export const metaApi = {
  channels: () => http.get('/meta/channels'),
  servers: () => http.get('/meta/servers'),
  adminRoles: () => http.get('/meta/admin-roles')
}

export const controlApi = {
  status: () => http.get('/monitor/status'),
  testEmail: () => http.post('/monitor/email/test')
}

export const deployApi = {
  servers: () => http.get('/deploy/servers'),
  createServer: (data) => http.post('/deploy/servers', data),
  updateServer: (id, data) => http.put(`/deploy/servers/${id}`, data),
  releases: () => http.get('/deploy/releases'),
  createRelease: (data) => http.post('/deploy/releases', data),
  jobs: () => http.get('/deploy/jobs'),
  job: (id) => http.get(`/deploy/jobs/${id}`),
  createJob: (data) => http.post('/deploy/jobs', data)
}

export const clientConfigApi = {
  list: () => http.get('/client-configs'),
  create: (data) => http.post('/client-configs', data),
  update: (id, data) => http.put(`/client-configs/${id}`, data),
  updateStatus: (id, status) => http.post(`/client-configs/${id}/status`, null, { params: { status } }),
  remove: (id) => http.delete(`/client-configs/${id}`)
}
