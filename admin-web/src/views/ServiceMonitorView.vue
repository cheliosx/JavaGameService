<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { controlApi } from '@/api'
import { hasPermission } from '@/store/auth'

const services = ref([])
const loading = ref(false)
const acting = ref('')
const canControl = computed(() => hasPermission('server:update'))

let timer = null

async function load() {
  loading.value = true
  try {
    services.value = await controlApi.status()
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function run(action, name, label) {
  if (!canControl.value) return
  if (action === 'stop' || action === 'restart') {
    try {
      await ElMessageBox.confirm(`确定${label}服务「${name}」吗？`, '服务操作', { type: 'warning' })
    } catch (e) {
      return
    }
  }
  acting.value = `${action}-${name}`
  try {
    if (action === 'start') await controlApi.start(name)
    else if (action === 'stop') await controlApi.stop(name)
    else await controlApi.restart(name)
    ElMessage.success('操作已提交')
    await load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    acting.value = ''
  }
}

async function startAll() {
  if (!canControl.value) return
  acting.value = 'all'
  try {
    await controlApi.startAll()
    ElMessage.success('启动命令已提交')
    await load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    acting.value = ''
  }
}

async function testEmail() {
  acting.value = 'email'
  try {
    const result = await controlApi.testEmail()
    if (result?.sent) ElMessage.success('测试邮件已发送')
    else ElMessage.warning('邮件未发送，请检查 SMTP 配置')
  } catch (e) {
    // 拦截器已提示
  } finally {
    acting.value = ''
  }
}

function tagType(service) {
  if (!service.checked) return 'info'
  return service.healthy ? 'success' : 'danger'
}

function tagText(service) {
  if (!service.checked) return '检查中'
  return service.healthy ? '运行中' : '异常'
}

function modeText(service) {
  if (service.managed) return '本机托管'
  if (service.healthy) return '外部运行'
  return '未启动'
}

function formatTime(value) {
  if (!value) return '尚未检查'
  return new Date(value).toLocaleString()
}

onMounted(() => {
  load()
  timer = window.setInterval(load, 10000)
})

onUnmounted(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<template>
  <div class="monitor-page">
    <div class="page-head">
      <div>
        <div class="title">服务监控</div>
        <div class="sub">登录服、游戏服、推送服的运行状态与进程托管</div>
      </div>
      <div class="actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button v-if="canControl" type="primary" :loading="acting === 'all'" @click="startAll">启动全部</el-button>
        <el-button v-if="canControl" :loading="acting === 'email'" @click="testEmail">测试告警邮件</el-button>
      </div>
    </div>

    <el-row :gutter="18">
      <el-col v-for="service in services" :key="service.name" :xs="24" :sm="24" :md="8">
        <el-card shadow="never" class="service-card">
          <div class="service-head">
            <div>
              <div class="service-title">{{ service.title }}</div>
              <div class="service-name">{{ service.name }}</div>
            </div>
            <el-tag :type="tagType(service)" effect="dark">{{ tagText(service) }}</el-tag>
          </div>

          <div class="meta-grid">
            <div><span>运行方式</span><strong>{{ modeText(service) }}</strong></div>
            <div><span>响应耗时</span><strong>{{ service.checked ? `${service.latencyMs} ms` : '-' }}</strong></div>
            <div><span>进程 PID</span><strong>{{ service.pid || '-' }}</strong></div>
            <div><span>连续失败</span><strong>{{ service.consecutiveFailures }} 次</strong></div>
          </div>

          <div class="message">{{ service.message || '等待首次检查' }}</div>
          <div class="checked-at">最后检查：{{ formatTime(service.checkedAt) }}</div>

          <div v-if="canControl" class="card-actions">
            <el-button
              v-if="!service.managed && !service.healthy"
              size="small"
              type="primary"
              :loading="acting === `start-${service.name}`"
              @click="run('start', service.name, '启动')"
            >启动</el-button>
            <el-button
              v-if="service.managed"
              size="small"
              :loading="acting === `stop-${service.name}`"
              @click="run('stop', service.name, '停止')"
            >停止</el-button>
            <el-button
              v-if="service.healthy"
              size="small"
              :loading="acting === `restart-${service.name}`"
              @click="run('restart', service.name, '重启')"
            >重启</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-empty v-if="!loading && services.length === 0" description="暂无服务状态" />
  </div>
</template>

<style scoped>
.monitor-page { display: flex; flex-direction: column; gap: 18px; }
.page-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; flex-wrap: wrap; }
.title { font-size: 24px; font-weight: 700; color: #0f172a; }
.sub { color: #64748b; margin-top: 6px; font-size: 13px; }
.actions { display: flex; gap: 8px; flex-wrap: wrap; }
.service-card { border-radius: 16px; height: 100%; }
.service-head { display: flex; justify-content: space-between; align-items: flex-start; }
.service-title { font-size: 17px; font-weight: 700; color: #0f172a; }
.service-name { color: #94a3b8; font-size: 12px; margin-top: 4px; }
.meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin: 18px 0 12px; }
.meta-grid span { display: block; color: #94a3b8; font-size: 12px; margin-bottom: 4px; }
.meta-grid strong { color: #1e293b; font-size: 14px; }
.message { background: #f8fafc; border: 1px solid #e2e8f0; border-radius: 10px; padding: 10px 12px; color: #475569; font-size: 12px; line-height: 1.6; word-break: break-all; min-height: 42px; }
.checked-at { color: #94a3b8; font-size: 12px; margin-top: 10px; }
.card-actions { display: flex; gap: 8px; margin-top: 14px; }
</style>
