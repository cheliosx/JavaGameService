<script setup>
import { onMounted, ref } from 'vue'
import { dashboardApi } from '@/api'
import {
  announcementTypeMap,
  formatChannels,
  formatDateTime,
  formatNumber
} from '@/utils/format'

const loading = ref(false)
const data = ref({
  accountCount: 0,
  roleCount: 0,
  serverCount: 0,
  activeAnnouncementCount: 0,
  todayRegisterCount: 0,
  todayLoginCount: 0,
  onlineCount: 0,
  recentAnnouncements: []
})

async function load() {
  loading.value = true
  try {
    data.value = await dashboardApi.overview()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <div class="stat-grid">
      <div class="stat-card">
        <div class="stat-label">账号总数</div>
        <div class="stat-value">{{ formatNumber(data.accountCount) }}</div>
        <div class="stat-foot">今日新增 {{ formatNumber(data.todayRegisterCount) }}</div>
        <div class="stat-icon"><el-icon><User /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">角色总数</div>
        <div class="stat-value">{{ formatNumber(data.roleCount) }}</div>
        <div class="stat-foot">跨 {{ formatNumber(data.serverCount) }} 个区服</div>
        <div class="stat-icon"><el-icon><Avatar /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">今日登录</div>
        <div class="stat-value">{{ formatNumber(data.todayLoginCount) }}</div>
        <div class="stat-foot">成功登录次数</div>
        <div class="stat-icon"><el-icon><TrendCharts /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">当前在线</div>
        <div class="stat-value">{{ formatNumber(data.onlineCount) }}</div>
        <div class="stat-foot">来自推送服实时上报</div>
        <div class="stat-icon"><el-icon><Connection /></el-icon></div>
      </div>
      <div class="stat-card">
        <div class="stat-label">生效公告</div>
        <div class="stat-value">{{ formatNumber(data.activeAnnouncementCount) }}</div>
        <div class="stat-foot">已上线公告数量</div>
        <div class="stat-icon"><el-icon><Bell /></el-icon></div>
      </div>
    </div>

    <div class="panel" style="margin-top: 18px">
      <div class="page-toolbar" style="margin-bottom: 4px">
        <div class="section-title" style="margin: 0">最新公告</div>
        <el-button text type="primary" @click="$router.push('/announcements')">查看全部</el-button>
      </div>
      <el-table :data="data.recentAnnouncements" empty-text="暂无公告">
        <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip />
        <el-table-column label="类型" width="90">
          <template #default="{ row }">
            <el-tag :type="announcementTypeMap[row.type]?.type || 'info'" effect="plain">
              {{ announcementTypeMap[row.type]?.label || '公告' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="渠道" width="150">
          <template #default="{ row }">{{ formatChannels(row.channelScope) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" effect="plain">
              {{ row.status === 1 ? '上线' : '下线' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>
