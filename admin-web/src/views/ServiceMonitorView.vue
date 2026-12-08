<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { controlApi } from '@/api'
import { hasPermission } from '@/store/auth'

const services = ref([])
const loading = ref(false)
const testingEmail = ref(false)
const canTestEmail = computed(() => hasPermission('server:update'))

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

async function testEmail() {
  testingEmail.value = true
  try {
    const result = await controlApi.testEmail()
    if (result?.sent) ElMessage.success('测试邮件已发送')
    else ElMessage.warning('邮件未发送，请检查 SMTP 配置')
  } catch (e) {
    // 拦截器已提示
  } finally {
    testingEmail.value = false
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
        <div class="sub">登录服、游戏服、推送服的健康状态，发布操作请前往“发布管理”</div>
      </div>
      <div class="actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button v-if="canTestEmail" :loading="testingEmail" @click="testEmail">测试告警邮件</el-button>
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
            <div><span>响应耗时</span><strong>{{ service.checked ? `${service.latencyMs} ms` : '-' }}</strong></div>
            <div><span>连续失败</span><strong>{{ service.consecutiveFailures }} 次</strong></div>
          </div>

          <div class="message">{{ service.message || '等待首次检查' }}</div>
          <div class="checked-at">最后检查：{{ formatTime(service.checkedAt) }}</div>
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
</style>
