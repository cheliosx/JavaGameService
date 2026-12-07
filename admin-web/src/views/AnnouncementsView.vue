<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { announcementApi, metaApi } from '@/api'
import { hasPermission } from '@/store/auth'
import { announcementTypeMap, formatChannels, formatDateTime } from '@/utils/format'

const channels = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)

const query = reactive({
  page: 1,
  size: 20,
  keyword: '',
  status: null,
  type: null,
  channel: ''
})

const channelOptions = computed(() => [
  { value: '*', label: '全渠道' },
  ...channels.value.map((item) => ({ value: item.code, label: item.label }))
])

const typeOptions = [
  { value: 1, label: '公告' },
  { value: 2, label: '活动' },
  { value: 3, label: '维护' }
]

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({
  title: '',
  content: '',
  type: 1,
  channelScope: ['*'],
  status: 0,
  priority: 0,
  timeRange: []
})

async function load() {
  loading.value = true
  try {
    const result = await announcementApi.list({ ...query })
    list.value = result.records
    total.value = result.total
  } finally {
    loading.value = false
  }
}

function search() {
  query.page = 1
  load()
}

onMounted(async () => {
  channels.value = await metaApi.channels()
  load()
})

function openCreate() {
  editingId.value = null
  Object.assign(form, {
    title: '',
    content: '',
    type: 1,
    channelScope: ['*'],
    status: 0,
    priority: 0,
    timeRange: []
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    title: row.title,
    content: row.content,
    type: row.type || 1,
    channelScope: !row.channelScope || row.channelScope === '*' ? ['*'] : row.channelScope.split(','),
    status: row.status,
    priority: row.priority || 0,
    timeRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : []
  })
  dialogVisible.value = true
}

function onChannelChange(value) {
  if (value.includes('*')) {
    form.channelScope = ['*']
  }
}

async function submit() {
  if (!form.title.trim()) {
    ElMessage.warning('请输入标题')
    return
  }
  if (!form.content.trim()) {
    ElMessage.warning('请输入内容')
    return
  }
  const payload = {
    title: form.title.trim(),
    content: form.content,
    type: form.type,
    channelScope: form.channelScope.length === 0 || form.channelScope.includes('*')
      ? '*'
      : form.channelScope.join(','),
    status: form.status,
    priority: form.priority,
    startTime: form.timeRange?.[0] || null,
    endTime: form.timeRange?.[1] || null
  }
  saving.value = true
  try {
    if (editingId.value) {
      await announcementApi.update(editingId.value, payload)
      ElMessage.success('公告已更新')
    } else {
      await announcementApi.create(payload)
      ElMessage.success('公告已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function toggleStatus(row) {
  const target = row.status === 1 ? 0 : 1
  await ElMessageBox.confirm(
    target === 1 ? '上线后会立即推送给所有在线玩家，确定上线？' : '确定下线该公告？',
    '提示',
    { type: 'warning' }
  )
  await announcementApi.updateStatus(row.id, target)
  ElMessage.success(target === 1 ? '公告已上线' : '公告已下线')
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除公告「${row.title}」？`, '删除确认', { type: 'warning' })
  await announcementApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}
</script>

<template>
  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" placeholder="搜索标题" clearable style="width: 200px" @keyup.enter="search" />
        <el-select v-model="query.channel" placeholder="渠道" clearable style="width: 140px" @change="search">
          <el-option v-for="item in channels" :key="item.code" :label="item.label" :value="item.code" />
        </el-select>
        <el-select v-model="query.type" placeholder="类型" clearable style="width: 110px" @change="search">
          <el-option v-for="item in typeOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 110px" @change="search">
          <el-option label="上线" :value="1" />
          <el-option label="下线" :value="0" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>
      <div class="toolbar-right">
        <el-button v-if="hasPermission('announcement:create')" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新建公告
        </el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无公告">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column label="类型" width="90">
        <template #default="{ row }">
          <el-tag :type="announcementTypeMap[row.type]?.type || 'info'" effect="plain">
            {{ announcementTypeMap[row.type]?.label || '公告' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="渠道" width="170">
        <template #default="{ row }">{{ formatChannels(row.channelScope) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain">
            {{ row.status === 1 ? '上线' : '下线' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="priority" label="权重" width="80" />
      <el-table-column label="生效时间" width="190">
        <template #default="{ row }">{{ formatDateTime(row.startTime) }} ~ {{ formatDateTime(row.endTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="210" fixed="right">
        <template #default="{ row }">
          <el-button v-if="hasPermission('announcement:update')" text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="hasPermission('announcement:update')" text :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '下线' : '上线' }}
          </el-button>
          <el-button v-if="hasPermission('announcement:delete')" text type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pager">
      <el-pagination
        v-model:current-page="query.page"
        v-model:page-size="query.size"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="load"
        @size-change="search"
      />
    </div>
  </div>

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑公告' : '新建公告'" width="640px" destroy-on-close>
    <el-form label-width="90px">
      <el-form-item label="标题" required>
        <el-input v-model="form.title" maxlength="128" show-word-limit />
      </el-form-item>
      <el-form-item label="内容" required>
        <el-input v-model="form.content" type="textarea" :rows="5" maxlength="2000" show-word-limit />
      </el-form-item>
      <el-form-item label="类型">
        <el-radio-group v-model="form.type">
          <el-radio-button v-for="item in typeOptions" :key="item.value" :value="item.value">
            {{ item.label }}
          </el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="可见渠道">
        <el-select v-model="form.channelScope" multiple style="width: 100%" @change="onChannelChange">
          <el-option v-for="item in channelOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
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
      <el-form-item label="权重">
        <el-input-number v-model="form.priority" :min="0" :max="9999" />
        <span class="muted" style="margin-left: 10px">数值越大越靠前</span>
      </el-form-item>
      <el-form-item label="立即上线">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>
