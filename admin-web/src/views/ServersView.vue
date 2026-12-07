<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { metaApi, serverApi } from '@/api'
import { hasPermission } from '@/store/auth'
import { formatChannels } from '@/utils/format'

const channels = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 20, keyword: '', status: null })

const channelOptions = computed(() => [
  { value: '*', label: '全渠道' },
  ...channels.value.map((item) => ({ value: item.code, label: item.label }))
])

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({
  name: '',
  host: '127.0.0.1',
  port: 8082,
  channelScope: ['*'],
  status: 1,
  sortOrder: 0,
  recommended: false,
  icon: '',
  description: ''
})

async function load() {
  loading.value = true
  try {
    const result = await serverApi.list({ ...query })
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
    name: '',
    host: '127.0.0.1',
    port: 8082,
    channelScope: ['*'],
    status: 1,
    sortOrder: 0,
    recommended: false,
    icon: '',
    description: ''
  })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.id
  Object.assign(form, {
    name: row.name,
    host: row.host,
    port: row.port,
    channelScope: !row.channelScope || row.channelScope === '*' ? ['*'] : row.channelScope.split(','),
    status: row.status,
    sortOrder: row.sortOrder || 0,
    recommended: !!row.recommended,
    icon: row.icon || '',
    description: row.description || ''
  })
  dialogVisible.value = true
}

function onChannelChange(value) {
  if (value.includes('*')) {
    form.channelScope = ['*']
  }
}

async function submit() {
  if (!form.name.trim()) {
    ElMessage.warning('请输入区服名')
    return
  }
  if (!form.host.trim()) {
    ElMessage.warning('请输入游戏服地址')
    return
  }
  const payload = {
    name: form.name.trim(),
    host: form.host.trim(),
    port: form.port,
    channelScope: form.channelScope.length === 0 || form.channelScope.includes('*')
      ? '*'
      : form.channelScope.join(','),
    status: form.status,
    sortOrder: form.sortOrder,
    recommended: form.recommended,
    icon: form.icon,
    description: form.description
  }
  saving.value = true
  try {
    if (editingId.value) {
      await serverApi.update(editingId.value, payload)
      ElMessage.success('区服已更新')
    } else {
      await serverApi.create(payload)
      ElMessage.success('区服已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除区服「${row.name}」？已有角色的区服不允许删除。`, '删除确认', { type: 'warning' })
  await serverApi.remove(row.id)
  ElMessage.success('已删除')
  load()
}
</script>

<template>
  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" placeholder="搜索区服名" clearable style="width: 200px" @keyup.enter="search" />
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="search">
          <el-option label="开放" :value="1" />
          <el-option label="维护" :value="0" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>
      <div class="toolbar-right">
        <el-button v-if="hasPermission('server:create')" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新建区服
        </el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无区服">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="区服名" min-width="150" />
      <el-table-column label="地址" min-width="170">
        <template #default="{ row }">{{ row.host }}:{{ row.port }}</template>
      </el-table-column>
      <el-table-column label="可见渠道" width="180">
        <template #default="{ row }">{{ formatChannels(row.channelScope) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'warning'" effect="plain">
            {{ row.status === 1 ? '开放' : '维护' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="推荐" width="80">
        <template #default="{ row }">
          <el-tag v-if="row.recommended" type="danger" effect="plain">推荐</el-tag>
          <span v-else class="muted">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="sortOrder" label="排序" width="80" />
      <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button v-if="hasPermission('server:update')" text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="hasPermission('server:delete')" text type="danger" @click="remove(row)">删除</el-button>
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

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑区服' : '新建区服'" width="600px" destroy-on-close>
    <el-form label-width="90px">
      <el-form-item label="区服名" required>
        <el-input v-model="form.name" maxlength="64" />
      </el-form-item>
      <el-form-item label="游戏服地址" required>
        <el-input v-model="form.host" placeholder="127.0.0.1" style="width: 260px" />
        <el-input-number v-model="form.port" :min="1" :max="65535" style="margin-left: 10px" />
      </el-form-item>
      <el-form-item label="可见渠道">
        <el-select v-model="form.channelScope" multiple style="width: 100%" @change="onChannelChange">
          <el-option v-for="item in channelOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="开放" inactive-text="维护" />
      </el-form-item>
      <el-form-item label="推荐">
        <el-switch v-model="form.recommended" />
      </el-form-item>
      <el-form-item label="排序">
        <el-input-number v-model="form.sortOrder" :min="0" :max="9999" />
        <span class="muted" style="margin-left: 10px">数值越小越靠前</span>
      </el-form-item>
      <el-form-item label="图标">
        <el-input v-model="form.icon" placeholder="图标 URL，可选" />
      </el-form-item>
      <el-form-item label="描述">
        <el-input v-model="form.description" type="textarea" :rows="3" maxlength="512" show-word-limit />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>
