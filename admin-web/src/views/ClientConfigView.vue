<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { clientConfigApi } from '@/api'
import { hasPermission } from '@/store/auth'

const canManage = computed(() => hasPermission('clientconfig:update'))
const list = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)

const form = reactive({
  name: '',
  channelScope: '*',
  platformScope: '*',
  promoScope: '*',
  serverDomain: '',
  configJson: '{\n  "customerServiceUrl": "https://game.example.com/support"\n}',
  priority: 0,
  status: 1,
  timeRange: []
})

async function load() {
  loading.value = true
  try {
    list.value = (await clientConfigApi.list()) || []
  } catch (e) {
    // 拦截器已提示
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    name: '',
    channelScope: '*',
    platformScope: '*',
    promoScope: '*',
    serverDomain: '',
    configJson: '{\n  "customerServiceUrl": "https://game.example.com/support"\n}',
    priority: 0,
    status: 1,
    timeRange: []
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    channelScope: row.channelScope || '*',
    platformScope: row.platformScope || '*',
    promoScope: row.promoScope || '*',
    serverDomain: row.serverDomain,
    configJson: row.configJson || '{}',
    priority: row.priority || 0,
    status: row.status === 1 ? 1 : 0,
    timeRange: row.startTime ? [row.startTime, row.endTime] : []
  })
  dialogVisible.value = true
}

async function submit() {
  if (!form.name.trim() || !form.serverDomain.trim()) {
    ElMessage.warning('请填写规则名称和服务器域名')
    return
  }
  let config
  try {
    config = JSON.parse(form.configJson || '{}')
  } catch (e) {
    ElMessage.warning('配置 JSON 格式不正确')
    return
  }
  if (config === null || Array.isArray(config) || typeof config !== 'object') {
    ElMessage.warning('配置必须是 JSON 对象')
    return
  }
  const payload = {
    name: form.name.trim(),
    channelScope: form.channelScope.trim() || '*',
    platformScope: form.platformScope.trim() || '*',
    promoScope: form.promoScope.trim() || '*',
    serverDomain: form.serverDomain.trim(),
    configJson: JSON.stringify(config),
    priority: form.priority || 0,
    status: form.status,
    startTime: form.timeRange?.[0] || null,
    endTime: form.timeRange?.[1] || null
  }
  saving.value = true
  try {
    if (editingId.value) {
      await clientConfigApi.update(editingId.value, payload)
      ElMessage.success('客户端配置已更新')
    } else {
      await clientConfigApi.create(payload)
      ElMessage.success('客户端配置已创建')
    }
    dialogVisible.value = false
    await load()
  } catch (e) {
    // 拦截器已提示
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  try {
    await clientConfigApi.updateStatus(row.id, row.status)
    ElMessage.success(row.status === 1 ? '配置已上线' : '配置已下线')
  } catch (e) {
    await load()
  }
}

async function remove(row) {
  try {
    await ElMessageBox.confirm(`确定删除客户端配置「${row.name}」吗？`, '删除确认', { type: 'warning' })
  } catch (e) {
    return
  }
  try {
    await clientConfigApi.remove(row.id)
    ElMessage.success('客户端配置已删除')
    await load()
  } catch (e) {
    // 拦截器已提示
  }
}

function formatTime(value) {
  return value ? new Date(value).toLocaleString() : '-'
}

onMounted(load)
</script>

<template>
  <div class="client-config-page">
    <div class="page-head">
      <div>
        <div class="title">客户端配置</div>
        <div class="sub">按渠道、平台、推广参数匹配规则，返回服务器域名和启动 K-V 配置</div>
      </div>
      <div class="actions">
        <el-button :loading="loading" @click="load">刷新</el-button>
        <el-button v-if="canManage" type="primary" @click="openCreate">新增规则</el-button>
      </div>
    </div>

    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="规则按优先级从高到低匹配；channel/platform/promo 为 * 时匹配全部，多个值使用英文逗号分隔。"
    />

    <el-table v-loading="loading" :data="list" empty-text="暂无客户端配置">
      <el-table-column prop="name" label="规则名称" min-width="150" />
      <el-table-column prop="channelScope" label="渠道" min-width="120" />
      <el-table-column prop="platformScope" label="平台" min-width="120" />
      <el-table-column prop="promoScope" label="推广参数" min-width="130" />
      <el-table-column prop="serverDomain" label="服务器域名" min-width="220" show-overflow-tooltip />
      <el-table-column prop="priority" label="优先级" width="90" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-switch
            v-model="row.status"
            :active-value="1"
            :inactive-value="0"
            :disabled="!canManage"
            @change="toggleStatus(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="生效时间" min-width="190">
        <template #default="{ row }">
          {{ row.startTime || row.endTime ? `${formatTime(row.startTime)} ~ ${formatTime(row.endTime)}` : '长期有效' }}
        </template>
      </el-table-column>
      <el-table-column v-if="canManage" label="操作" width="110" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="dialogVisible" :title="editingId ? '编辑客户端配置' : '新增客户端配置'" width="760px">
      <el-form label-width="110px">
        <el-form-item label="规则名称"><el-input v-model="form.name" placeholder="例如：抖音 Android 推广包" /></el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="渠道范围">
              <el-input v-model="form.channelScope" placeholder="* 或 wechat_mini,douyin_mini" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="平台范围">
              <el-input v-model="form.platformScope" placeholder="* 或 android,ios,wechat" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="推广范围">
              <el-input v-model="form.promoScope" placeholder="* 或 campaign_a,channel_b" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="服务器域名">
          <el-input v-model="form.serverDomain" placeholder="https://game.example.com" />
        </el-form-item>
        <el-form-item label="配置 JSON">
          <el-input
            v-model="form.configJson"
            type="textarea"
            :rows="10"
            placeholder="必须是 JSON 对象，值支持字符串、数字、布尔和嵌套结构"
          />
          <div class="field-hint">示例：{"customerServiceUrl":"https://...","enableShare":true,"maxRetry":3}</div>
        </el-form-item>
        <el-row :gutter="12">
          <el-col :span="8">
            <el-form-item label="优先级">
              <el-input-number v-model="form.priority" :min="0" :max="9999" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态">
              <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="上线" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="生效时间">
          <el-date-picker
            v-model="form.timeRange"
            type="datetimerange"
            value-format="YYYY-MM-DDTHH:mm:ss"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.client-config-page { display: flex; flex-direction: column; gap: 16px; }
.page-head { display: flex; justify-content: space-between; align-items: flex-end; gap: 16px; }
.title { font-size: 24px; font-weight: 700; color: #0f172a; }
.sub { color: #64748b; margin-top: 6px; font-size: 13px; }
.actions { display: flex; gap: 8px; }
.field-hint { color: #94a3b8; font-size: 12px; line-height: 1.6; margin-top: 4px; }
</style>
