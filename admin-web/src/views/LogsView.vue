<script setup>
import { onMounted, reactive, ref } from 'vue'
import { logApi } from '@/api'
import { formatDateTime } from '@/utils/format'

const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({
  page: 1,
  size: 20,
  module: '',
  keyword: '',
  dateRange: []
})

const moduleOptions = ['认证', '账号', '角色', '公告', '区服', '推送', '邮件', '管理员', '权限']

async function load() {
  loading.value = true
  try {
    const result = await logApi.list({
      page: query.page,
      size: query.size,
      module: query.module || undefined,
      keyword: query.keyword || undefined,
      start: query.dateRange?.[0] || undefined,
      end: query.dateRange?.[1] || undefined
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

onMounted(load)
</script>

<template>
  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-select v-model="query.module" placeholder="模块" clearable style="width: 130px" @change="search">
          <el-option v-for="item in moduleOptions" :key="item" :label="item" :value="item" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="操作人 / 动作 / 详情" clearable style="width: 220px" @keyup.enter="search" />
        <el-date-picker
          v-model="query.dateRange"
          type="datetimerange"
          value-format="YYYY-MM-DDTHH:mm:ss"
          start-placeholder="开始时间"
          end-placeholder="结束时间"
          style="width: 360px"
          @change="search"
        />
        <el-button type="primary" @click="search">查询</el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无日志">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="时间" width="180">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column prop="username" label="操作人" width="130" />
      <el-table-column prop="module" label="模块" width="100" />
      <el-table-column prop="action" label="动作" width="170" />
      <el-table-column prop="detail" label="详情" min-width="320" show-overflow-tooltip />
      <el-table-column prop="ip" label="IP" width="140" />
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
