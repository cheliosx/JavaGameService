import axios from 'axios'

const setupHttp = axios.create({
  baseURL: '/api/setup',
  timeout: 60000
})

function unwrap(request) {
  return request.then((response) => {
    const body = response.data
    if (body && typeof body.code === 'number' && body.code !== 0) {
      throw new Error(body.message || '请求失败')
    }
    return body?.data
  }).catch((error) => {
    const message = error.response?.data?.message || error.message || '请求失败'
    throw new Error(message)
  })
}

function tokenHeader(token) {
  return { headers: { 'X-Setup-Token': token } }
}

export const setupApi = {
  status: () => unwrap(setupHttp.get('/status')),
  testMysql: (data, token) => unwrap(setupHttp.post('/test/mysql', data, tokenHeader(token))),
  testRedis: (data, token) => unwrap(setupHttp.post('/test/redis', data, tokenHeader(token))),
  testEmail: (data, token) => unwrap(setupHttp.post('/test/email', data, tokenHeader(token))),
  complete: (data, token) => unwrap(setupHttp.post('/complete', data, tokenHeader(token)))
}
