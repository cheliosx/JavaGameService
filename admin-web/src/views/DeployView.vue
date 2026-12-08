<script setup>
import { computed, onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deployApi } from '@/api'
import { hasPermission } from '@/store/auth'

const canManage = computed(() => hasPermission('deploy:manage'))
const canExecute = computed(() => hasPermission('deploy:execute'))

const activeTab = ref('servers')
const servers = ref([])
const releases = ref([])
const jobs = ref([])
const loading = ref(false)

const serverVisible = ref(false)
const serverSaving = ref(false)
const serverForm = reactive({
  id: null,
  name: '',
  host: '',
  sshPort: 22,
  deployUser: 'deploy',
  sshKeyName: '',
  serviceList: ['login', 'game', 'push'],
  workDir: '/opt/chelios',
  status: 1
})

const releaseVisible = ref(false)
const releaseSaving = ref(false)
const releaseForm = reactive({
  service: 'game',
  version: '',
  artifactUrl: '',
  sha256: '',
  description: ''
})

const jobVisible = ref(false)
const jobSaving = ref(false)
const jobForm = reactive({
  targetId: null,
  service: 'game',
  releaseId: null,
  jobAction: 'DEPLOY',
  healthUrl: ''
})

const jobDetailVisible = ref(false)
const jobDetail = ref(null)
let timer = null

const serverMap = computed(() => Object.fromEntries(servers.value.map((item) => [item.id, item])))
const releaseMap = computed(() => Object.fromEntries(releases.value.map((item) => [item.id, item])))
const jobReleases = computed(() => releases.value.filter((item) => item.service === jobForm.service))
const selectedServer = computed(() => serverMap.value[jobForm.targetId])
const jobServices = computed(() => {
  const services = selectedServer.value?.services || 'login,game,push'
  return services.split(',').filter(Boolean)
})

async function loadAll() {
  loading.value = true
  try {
    const [serverList, releaseList, jobList] = await Promise.all([
      deployApi.servers(),
      deployApi.releases(),
      deployApi.jobs()
    ])
    servers.value = serverList || []
    releases.value = releaseList || []
    jobs.value = jobList || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

async function loadJobs() {
  try {
    jobs.value = (await deployApi.jobs()) || []
  } catch (e) {
    // 拦截器已提示
  }
}

function openServer(row) {
  if (row) {
    serverForm.id = row.id
    serverForm.name = row.name
    serverForm.host = row.host
    serverForm.sshPort = row.sshPort
    serverForm.deployUser = row.deployUser
    serverForm.sshKeyName = row.sshKeyName
    serverForm.serviceList = (row.services || '').split(',').filter(Boolean)
    serverForm.workDir = row.workDir
    serverForm.status = row.status
  } else {
    Object.assign(serverForm, {
      id: null,
      name: '',
      host: '',
      sshPort: 22,
      deployUser: 'deploy',
      sshKeyName: '',
      serviceList: ['login', 'game', 'push'],
      workDir: '/opt/chelios',
      status: 1
    })
  }
  serverVisible.value = true
}

async function saveServer() {
  if (!serverForm.name || !serverForm.host || !serverForm.sshKeyName || serverForm.serviceList.length === 0) {
    ElMessage.warning('请填写服务器名称、地址、密钥并至少选择一个服务')
    return
  }
  serverSaving.value = true
  try {
    const payload = {
      name: serverForm.name,
      host: serverForm.host,
      sshPort: serverForm.sshPort,
      deployUser: serverForm.deployUser,
      sshKeyName: serverForm.sshKeyName,
      services: serverForm.serviceList.join(','),
      workDir: serverForm.workDir,
      status: serverForm.status
    }
    if (serverForm.id) {
      await deployApi.updateServer(serverForm.id, payload)
    } else {
      await deployApi.createServer(payload)
    }
    ElMessage.success('服务器配置已保存')
    serverVisible.value = false
    await loadAll()
  } catch (e) {
    // 拦截器已提示
  } finally {
    serverSaving.value = false
  }
}

function openRelease() {
  Object.assign(releaseForm, {
    service: 'game',
    version: '',
    artifactUrl: '',
    sha256: '',
    description: ''
  })
  releaseVisible.value = true
}

async function saveRelease() {
  if (!releaseForm.version || !releaseForm.artifactUrl || !releaseForm.sha256) {
    ElMessage.warning('请填写版本、制品地址和 SHA256')
    return
  }
  releaseSaving.value = true
  try {
    await deployApi.createRelease({ ...releaseForm })
    ElMessage.success('发布版本已登记')
    releaseVisible.value = false
    await loadAll()
  } catch (e) {
    // 拦截器已提示
  } finally {
    releaseSaving.value = false
  }
}

function defaultHealthUrl() {
  const host = selectedServer.value?.host || '127.0.0.1'
  if (jobForm.service === 'login') return `http://${host}:8081/api/meta/health`
  if (jobForm.service === 'game') return `http://${host}:8082/api/game/health`
  return `http://${host}:8093/actuator/health`
}

function onJobServiceChange() {
  const match = jobReleases.value.find((item) => item.id === jobForm.releaseId)
  if (!match) jobForm.releaseId = null
  jobForm.healthUrl = defaultHealthUrl()
}

function onJobTargetChange() {
  if (!jobServices.value.includes(jobForm.service) && jobServices.value.length > 0) {
    jobForm.service = jobServices.value[0]
  }
  jobForm.healthUrl = defaultHealthUrl()
}

function openJob() {
  Object.assign(jobForm, {
    targetId: servers.value[0]?.id || null,
    service: 'game',
    releaseId: null,
    jobAction: 'DEPLOY',
    healthUrl: ''
  })
  onJobTargetChange()
  jobVisible.value = true
}

async function saveJob() {
  if (!jobForm.targetId || !jobForm.releaseId) {
    ElMessage.warning('请选择目标服务器和发布版本')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确认发布 ${jobForm.service} 到 ${selectedServer.value?.name || ''}？`,
      '发布确认',
      { type: 'warning' }
    )
  } catch (e) {
    return
  }
  jobSaving.value = true
  try {
    await deployApi.createJob({ ...jobForm })
    ElMessage.success('发布任务已创建，等待 deploy-worker 执行')
    jobVisible.value = false
    activeTab.value = 'jobs'
    await loadJobs()
  } catch (e) {
    // 拦截器已提示
  } finally {
    jobSaving.value = false
  }
}

async function showJob(row) {
  try {
    jobDetail.value = await deployApi.job(row.id)
    jobDetailVisible.value = true
  } catch (e) {
    // 拦截器已提示
  }
}

function statusType(status) {
  if (status === 'SUCCESS') return 'success'
  if (status === 'FAILED') return 'danger'
  if (status === 'RUNNING') return 'warning'
  return 'info'
}

function statusText(status) {
  return {
    PENDING: '等待执行',
    RUNNING: '执行中',
    SUCCESS: '成功',
    FAILED: '失败'
  }[status] || status
}

function serviceText(service) {
  return { login: '登录服', game: '游戏服', push: '推送服' }[service] || service
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString() : '-'
}

onMounted(() => {
  loadAll()
  timer = window.setInterval(loadJobs, 8000)
})

onUnmounted(() => {
  if (timer) window.clearInterval(timer)
})
</script>

<template>
  <div class="deploy-page">
    <div class="page-head">
      <div>
        <div class="title">发布管理</div>
        <div class="sub">维护目标服务器，登记 jar 版本，创建 Ansible 发布任务</div>
      </div>
      <el-button :loading="loading" @click="loadAll">刷新</el-button>
    </div>

    <el-tabs v-model="activeTab" class="deploy-tabs">
      <el-tab-pane label="服务器" name="servers">
        <div class="toolbar">
          <el-button v-if="canManage" type="primary" @click="openServer()">新增服务器</el-button>
        </div>
        <el-table :data="servers" empty-text="暂无服务器">
          <el-table-column prop="name" label="名称" min-width="140" />
          <el-table-column prop="host" label="SSH 地址" min-width="150" />
          <el-table-column prop="sshPort" label="端口" width="80" />
          <el-table-column prop="deployUser" label="部署用户" width="110" />
          <el-table-column prop="sshKeyName" label="Worker 密钥" min-width="120" />
          <el-table-column prop="services" label="可部署服务" min-width="150" />
          <el-table-column prop="workDir" label="工作目录" min-width="160" />
          <el-table-column label="状态" width="80">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain">
                {{ row.status === 1 ? '启用' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column v-if="canManage" label="操作" width="90">
            <template #default="{ row }">
              <el-button link type="primary" @click="openServer(row)">编辑</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="发布版本" name="releases">
        <div class="toolbar">
          <el-button v-if="canManage" type="primary" @click="openRelease">登记版本</el-button>
        </div>
        <el-table :data="releases" empty-text="暂无发布版本">
          <el-table-column prop="service" label="服务" width="100">
            <template #default="{ row }">{{ serviceText(row.service) }}</template>
          </el-table-column>
          <el-table-column prop="version" label="版本" min-width="120" />
          <el-table-column prop="artifactUrl" label="制品地址" min-width="260" show-overflow-tooltip />
          <el-table-column prop="sha256" label="SHA256" min-width="220" show-overflow-tooltip />
          <el-table-column prop="description" label="说明" min-width="140" show-overflow-tooltip />
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="发布任务" name="jobs">
        <div class="toolbar">
          <el-button v-if="canExecute" type="primary" @click="openJob">创建发布任务</el-button>
        </div>
        <el-table :data="jobs" empty-text="暂无发布任务">
          <el-table-column prop="id" label="#" width="70" />
          <el-table-column label="服务器" min-width="140">
            <template #default="{ row }">{{ serverMap[row.targetId]?.name || row.targetId }}</template>
          </el-table-column>
          <el-table-column label="服务" width="100">
            <template #default="{ row }">{{ serviceText(row.service) }}</template>
          </el-table-column>
          <el-table-column label="版本" min-width="120">
            <template #default="{ row }">{{ releaseMap[row.releaseId]?.version || row.releaseId }}</template>
          </el-table-column>
          <el-table-column prop="jobAction" label="动作" width="100" />
          <el-table-column label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.status)" effect="plain">{{ statusText(row.status) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="创建时间" width="180">
            <template #default="{ row }">{{ formatTime(row.createdAt) }}</template>
          </el-table-column>
          <el-table-column label="操作" width="90">
            <template #default="{ row }">
              <el-button link type="primary" @click="showJob(row)">详情</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="serverVisible" :title="serverForm.id ? '编辑服务器' : '新增服务器'" width="680px">
      <el-form label-width="100px">
        <el-form-item label="名称"><el-input v-model="serverForm.name" /></el-form-item>
        <el-row :gutter="12">
          <el-col :span="14"><el-form-item label="SSH 地址"><el-input v-model="serverForm.host" placeholder="10.0.1.12" /></el-form-item></el-col>
          <el-col :span="10">
            <el-form-item label="SSH 端口">
              <el-input-number v-model="serverForm.sshPort" :min="1" :max="65535" :controls="false" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="12">
          <el-col :span="9"><el-form-item label="部署用户"><el-input v-model="serverForm.deployUser" placeholder="deploy" /></el-form-item></el-col>
          <el-col :span="15">
            <el-form-item label="密钥文件名">
              <el-input v-model="serverForm.sshKeyName" placeholder="game-1.pem" />
              <div class="field-hint">密钥需预先放在 deploy-worker 的 DEPLOY_SSH_KEY_DIR，这里只填文件名</div>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="可部署服务">
          <el-checkbox-group v-model="serverForm.serviceList">
            <el-checkbox label="login">登录服</el-checkbox>
            <el-checkbox label="game">游戏服</el-checkbox>
            <el-checkbox label="push">推送服</el-checkbox>
          </el-checkbox-group>
        </el-form-item>
        <el-form-item label="工作目录"><el-input v-model="serverForm.workDir" /></el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="serverForm.status" :active-value="1" :inactive-value="0" active-text="启用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="serverVisible = false">取消</el-button>
        <el-button type="primary" :loading="serverSaving" @click="saveServer">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="releaseVisible" title="登记发布版本" width="640px">
      <el-form label-width="100px">
        <el-form-item label="服务">
          <el-select v-model="releaseForm.service">
            <el-option label="登录服" value="login" />
            <el-option label="游戏服" value="game" />
            <el-option label="推送服" value="push" />
          </el-select>
        </el-form-item>
        <el-form-item label="版本号"><el-input v-model="releaseForm.version" placeholder="1.0.0" /></el-form-item>
        <el-form-item label="制品地址"><el-input v-model="releaseForm.artifactUrl" placeholder="https://oss.../game-server-1.0.0.jar" /></el-form-item>
        <el-form-item label="SHA256"><el-input v-model="releaseForm.sha256" /></el-form-item>
        <el-form-item label="说明"><el-input v-model="releaseForm.description" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="releaseVisible = false">取消</el-button>
        <el-button type="primary" :loading="releaseSaving" @click="saveRelease">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="jobVisible" title="创建发布任务" width="620px">
      <el-form label-width="110px">
        <el-form-item label="目标服务器">
          <el-select v-model="jobForm.targetId" placeholder="请选择" @change="onJobTargetChange">
            <el-option v-for="item in servers" :key="item.id" :label="`${item.name} (${item.host})`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="服务">
          <el-select v-model="jobForm.service" @change="onJobServiceChange">
            <el-option v-for="item in jobServices" :key="item" :label="serviceText(item)" :value="item" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布版本">
          <el-select v-model="jobForm.releaseId" placeholder="请选择已登记版本">
            <el-option v-for="item in jobReleases" :key="item.id" :label="`${item.version} · ${item.description || ''}`" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="动作">
          <el-select v-model="jobForm.jobAction">
            <el-option label="部署" value="DEPLOY" />
            <el-option label="回滚" value="ROLLBACK" />
          </el-select>
        </el-form-item>
        <el-form-item label="健康检查"><el-input v-model="jobForm.healthUrl" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="jobVisible = false">取消</el-button>
        <el-button type="primary" :loading="jobSaving" @click="saveJob">创建任务</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="jobDetailVisible" title="发布任务详情" width="720px">
      <template v-if="jobDetail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="任务">#{{ jobDetail.id }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusText(jobDetail.status) }}</el-descriptions-item>
          <el-descriptions-item label="服务器">{{ serverMap[jobDetail.targetId]?.name }}</el-descriptions-item>
          <el-descriptions-item label="服务">{{ serviceText(jobDetail.service) }}</el-descriptions-item>
          <el-descriptions-item label="版本">{{ releaseMap[jobDetail.releaseId]?.version }}</el-descriptions-item>
          <el-descriptions-item label="Worker">{{ jobDetail.workerId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ formatTime(jobDetail.startedAt) }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ formatTime(jobDetail.finishedAt) }}</el-descriptions-item>
        </el-descriptions>
        <div class="job-message">{{ jobDetail.message || '暂无执行日志' }}</div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.deploy-page { display: flex; flex-direction: column; gap: 16px; }
.page-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; }
.title { font-size: 24px; font-weight: 700; color: #0f172a; }
.sub { color: #64748b; margin-top: 6px; font-size: 13px; }
.deploy-tabs { background: #fff; border-radius: 14px; padding: 4px 18px 18px; }
.toolbar { margin-bottom: 12px; }
.job-message { margin-top: 16px; padding: 14px; background: #0f172a; color: #cbd5e1; border-radius: 10px; white-space: pre-wrap; word-break: break-all; max-height: 360px; overflow: auto; font-family: Consolas, monospace; font-size: 12px; line-height: 1.65; }
.field-hint { color: #94a3b8; font-size: 12px; line-height: 1.5; margin-top: 4px; }
</style>
