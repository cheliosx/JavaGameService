<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { mailApi, metaApi } from '@/api'
import { formatDateTime } from '@/utils/format'

const servers = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 20, accountId: null, keyword: '' })

const sending = ref(false)
const form = reactive({
  accountId: null,
  serverId: null,
  mailType: 'REWARD',
  title: '',
  content: ''
})

async function load() {
  loading.value = true
  try {
    const result = await mailApi.list({
      page: query.page,
      size: query.size,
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

async function send() {
  if (!form.accountId) {
    ElMessage.warning('请输入账号 ID')
    return
  }
  if (!form.title.trim() || !form.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  sending.value = true
  try {
    await mailApi.send({
      accountId: form.accountId,
      serverId: form.serverId || null,
      mailType: form.mailType,
      title: form.title.trim(),
      content: form.content
    })
    ElMessage.success('邮件已发送并写入推送队列')
    form.title = ''
    form.content = ''
    query.accountId = form.accountId
    load()
  } finally {
    sending.value = false
  }
}
</script>

<template>
  <div class="panel">
    <div class="section-title">发送邮件</div>
    <el-alert
      title="邮件先入库再推送：在线玩家即时收到提醒，离线玩家上线连上推送服后自动补发。"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 18px"
    />
    <el-form label-width="90px" style="max-width: 680px">
      <el-form-item label="账号 ID" required>
        <el-input v-model.number="form.accountId" placeholder="接收玩家账号 ID" style="width: 220px" />
      </el-form-item>
      <el-form-item label="区服">
        <el-select v-model="form.serverId" placeholder="不限区服" clearable style="width: 220px">
          <el-option v-for="item in servers" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="邮件类型">
        <el-select v-model="form.mailType" style="width: 220px">
          <el-option label="奖励补偿" value="REWARD" />
          <el-option label="系统通知" value="SYSTEM" />
          <el-option label="活动邮件" value="ACTIVITY" />
        </el-select>
      </el-form-item>
      <el-form-item label="标题" required>
        <el-input v-model="form.title" maxlength="128" show-word-limit />
      </el-form-item>
      <el-form-item label="内容" required>
        <el-input v-model="form.content" type="textarea" :rows="4" maxlength="2000" show-word-limit />
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :loading="sending" @click="send">
          <el-icon><Message /></el-icon>发送邮件
        </el-button>
      </el-form-item>
    </el-form>
  </div>

  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.accountId" placeholder="账号 ID" clearable style="width: 140px" @keyup.enter="search" />
        <el-input v-model="query.keyword" placeholder="邮件标题" clearable style="width: 200px" @keyup.enter="search" />
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无邮件">
      <el-table-column prop="mail.id" label="邮件ID" width="90" />
      <el-table-column prop="mail.accountId" label="账号" width="100" />
      <el-table-column prop="accountName" label="用户名" width="140" />
      <el-table-column prop="mail.title" label="标题" min-width="200" show-overflow-tooltip />
      <el-table-column prop="mail.mailType" label="类型" width="110" />
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.mail.status === 1 ? 'info' : 'warning'" effect="plain">
            {{ row.mail.status === 1 ? '已读' : '未读' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="发送时间" width="180">
        <template #default="{ row }">{{ formatDateTime(row.mail.createdAt) }}</template>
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
</template>
