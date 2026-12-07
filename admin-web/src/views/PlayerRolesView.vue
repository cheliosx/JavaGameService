<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { metaApi, playerRoleApi } from '@/api'
import { hasPermission } from '@/store/auth'
import { formatDateTime, formatNumber } from '@/utils/format'

const servers = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 20, serverId: null, accountId: null, keyword: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const current = ref(null)
const form = reactive({ level: 1, exp: 0, gold: 0, diamond: 0, status: 1 })

async function load() {
  loading.value = true
  try {
    const result = await playerRoleApi.list({
      page: query.page,
      size: query.size,
      serverId: query.serverId || undefined,
      accountId: query.accountId || undefined,
      keyword: query.keyword || undefined
    })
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
  servers.value = await metaApi.servers()
  load()
})

function openEdit(row) {
  current.value = row
  Object.assign(form, {
    level: row.level,
    exp: row.exp,
    gold: row.gold,
    diamond: row.diamond,
    status: row.status
  })
  dialogVisible.value = true
}

async function submit() {
  if (!current.value) return
  saving.value = true
  try {
    await playerRoleApi.update(current.value.id, { ...form })
    ElMessage.success('角色数据已更新')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.serverId" placeholder="区服" clearable style="width: 150px" @change="search">
          <el-option v-for="item in servers" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
        <el-input v-model="query.accountId" placeholder="账号 ID" clearable style="width: 130px" @keyup.enter="search" />
        <el-input v-model="query.keyword" placeholder="角色名" clearable style="width: 160px" @keyup.enter="search" />
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无角色">
      <el-table-column prop="id" label="角色ID" width="90" />
      <el-table-column label="账号" min-width="150">
        <template #default="{ row }">
          <div>{{ row.accountName || '-' }}</div>
          <div class="muted">{{ row.accountNickname }}</div>
        </template>
      </el-table-column>
      <el-table-column prop="serverId" label="区服" width="80" />
      <el-table-column prop="name" label="角色名" min-width="130" />
      <el-table-column prop="level" label="等级" width="80" />
      <el-table-column label="金币" width="110">
        <template #default="{ row }">{{ formatNumber(row.gold) }}</template>
      </el-table-column>
      <el-table-column label="钻石" width="110">
        <template #default="{ row }">{{ formatNumber(row.diamond) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain">
            {{ row.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" width="180">
        <template #default="{ row }">{{ formatDateTime(row.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="{ row }">
          <el-button v-if="hasPermission('player:update')" text type="primary" @click="openEdit(row)">修改</el-button>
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

  <el-dialog v-model="dialogVisible" title="修改角色数据" width="480px">
    <el-alert
      title="修改后会立即使游戏服本地缓存失效，在线玩家下次请求即可看到新数据"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 16px"
    />
    <el-form label-width="90px">
      <el-form-item label="角色">
        <span>{{ current?.name }}（ID {{ current?.id }}）</span>
      </el-form-item>
      <el-form-item label="等级">
        <el-input-number v-model="form.level" :min="1" :max="999" />
      </el-form-item>
      <el-form-item label="经验">
        <el-input-number v-model="form.exp" :min="0" />
      </el-form-item>
      <el-form-item label="金币">
        <el-input-number v-model="form.gold" :min="0" />
      </el-form-item>
      <el-form-item label="钻石">
        <el-input-number v-model="form.diamond" :min="0" />
      </el-form-item>
      <el-form-item label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="禁用" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>
