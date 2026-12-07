<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { accountApi, metaApi } from '@/api'
import { hasPermission } from '@/store/auth'
import { accountStatusMap, channelLabel, formatDateTime } from '@/utils/format'

const channels = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 20, channel: '', keyword: '', status: null })

const detailVisible = ref(false)
const detailLoading = ref(false)
const detail = ref(null)

async function load() {
  loading.value = true
  try {
    const result = await accountApi.list({ ...query })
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

async function openDetail(row) {
  detailVisible.value = true
  detailLoading.value = true
  try {
    detail.value = await accountApi.detail(row.id)
  } finally {
    detailLoading.value = false
  }
}

async function toggleBan(row) {
  const banned = row.status === 2
  const target = banned ? 1 : 2
  await ElMessageBox.confirm(
    banned ? `确定解封账号「${row.nickname || row.externalId}」？` : `确定封禁账号「${row.nickname || row.externalId}」？封禁后立即生效。`,
    '账号状态',
    { type: 'warning' }
  )
  await accountApi.updateStatus(row.id, target)
  ElMessage.success(banned ? '已解封' : '已封禁')
  load()
  if (detailVisible.value && detail.value?.account?.id === row.id) {
    detail.value = await accountApi.detail(row.id)
  }
}
</script>

<template>
  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" placeholder="用户名 / 昵称 / 渠道ID" clearable style="width: 230px" @keyup.enter="search" />
        <el-select v-model="query.channel" placeholder="渠道" clearable style="width: 140px" @change="search">
          <el-option v-for="item in channels" :key="item.code" :label="item.label" :value="item.code" />
        </el-select>
        <el-select v-model="query.status" placeholder="状态" clearable style="width: 120px" @change="search">
          <el-option label="正常" :value="1" />
          <el-option label="封禁" :value="2" />
          <el-option label="禁用" :value="0" />
        </el-select>
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无账号">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="渠道" width="120">
        <template #default="{ row }">
          <el-tag effect="plain">{{ channelLabel(row.channel) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="用户名" width="150">
        <template #default="{ row }">{{ row.username || '-' }}</template>
      </el-table-column>
      <el-table-column prop="nickname" label="昵称" min-width="140" show-overflow-tooltip />
      <el-table-column label="渠道标识" min-width="180" show-overflow-tooltip>
        <template #default="{ row }">{{ row.externalId }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="accountStatusMap[row.status]?.type || 'info'" effect="plain">
            {{ accountStatusMap[row.status]?.label || row.status }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" width="180">
        <template #default="{ row }">{{ formatDateTime(row.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="注册时间" width="180">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" @click="openDetail(row)">详情</el-button>
          <el-button
            v-if="hasPermission('account:update')"
            text
            :type="row.status === 2 ? 'success' : 'danger'"
            @click="toggleBan(row)"
          >
            {{ row.status === 2 ? '解封' : '封禁' }}
          </el-button>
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

  <el-drawer v-model="detailVisible" title="账号详情" size="560px">
    <div v-loading="detailLoading">
      <template v-if="detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="账号 ID">{{ detail.account.id }}</el-descriptions-item>
          <el-descriptions-item label="渠道">{{ channelLabel(detail.account.channel) }}</el-descriptions-item>
          <el-descriptions-item label="用户名">{{ detail.account.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="昵称">{{ detail.account.nickname }}</el-descriptions-item>
          <el-descriptions-item label="渠道标识">{{ detail.account.externalId }}</el-descriptions-item>
          <el-descriptions-item label="UnionId">{{ detail.account.unionId || '-' }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="accountStatusMap[detail.account.status]?.type || 'info'" effect="plain">
              {{ accountStatusMap[detail.account.status]?.label || detail.account.status }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册 IP">{{ detail.account.registerIp || '-' }}</el-descriptions-item>
          <el-descriptions-item label="最后登录">{{ formatDateTime(detail.account.lastLoginAt) }}</el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDateTime(detail.account.createdAt) }}</el-descriptions-item>
        </el-descriptions>

        <div class="section-title" style="margin-top: 22px">角色列表</div>
        <el-table :data="detail.roles" empty-text="暂无角色">
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="角色名" min-width="120" />
          <el-table-column prop="serverId" label="区服" width="80" />
          <el-table-column prop="level" label="等级" width="70" />
          <el-table-column prop="gold" label="金币" width="90" />
          <el-table-column prop="status" label="状态" width="80">
            <template #default="{ row }">{{ row.status === 1 ? '正常' : '禁用' }}</template>
          </el-table-column>
        </el-table>
      </template>
    </div>
  </el-drawer>
</template>
