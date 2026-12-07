<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pushApi } from '@/api'
import { privatePushTypeOptions, pushTypeOptions } from '@/utils/format'

const activeTab = ref('global')
const globalSending = ref(false)
const userSending = ref(false)

const globalForm = reactive({ type: 'SYSTEM', title: '', content: '' })
const userForm = reactive({ accountId: null, type: 'SYSTEM', title: '', content: '' })

async function sendGlobal() {
  if (!globalForm.title.trim() || !globalForm.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  await ElMessageBox.confirm('全服推送会立即发送给所有在线玩家，确定发送？', '全服推送', { type: 'warning' })
  globalSending.value = true
  try {
    await pushApi.global({ ...globalForm })
    ElMessage.success('已写入推送队列')
    globalForm.title = ''
    globalForm.content = ''
  } finally {
    globalSending.value = false
  }
}

async function sendUser() {
  if (!userForm.accountId) {
    ElMessage.warning('请输入账号 ID')
    return
  }
  if (!userForm.title.trim() || !userForm.content.trim()) {
    ElMessage.warning('请填写标题和内容')
    return
  }
  await ElMessageBox.confirm(
    '定向推送：玩家在线立即收到，不在线则上线后补发。确定发送？',
    '定向推送',
    { type: 'warning' }
  )
  userSending.value = true
  try {
    await pushApi.user({ ...userForm })
    ElMessage.success('已写入推送队列')
    userForm.title = ''
    userForm.content = ''
  } finally {
    userSending.value = false
  }
}
</script>

<template>
  <div class="panel">
    <el-tabs v-model="activeTab">
      <el-tab-pane label="全服推送" name="global">
        <el-alert
          title="全局推送对所有在线玩家广播一次，不保存离线消息；适合系统提示、活动预告、世界公告。"
          type="info"
          :closable="false"
          show-icon
          style="margin-bottom: 18px"
        />
        <el-form label-width="90px" style="max-width: 640px">
          <el-form-item label="推送类型">
            <el-select v-model="globalForm.type" style="width: 220px">
              <el-option v-for="item in pushTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="标题">
            <el-input v-model="globalForm.title" maxlength="128" show-word-limit placeholder="例如：全服双倍活动开启" />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="globalForm.content" type="textarea" :rows="4" maxlength="2000" show-word-limit />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="globalSending" @click="sendGlobal">
              <el-icon><Promotion /></el-icon>发送全服推送
            </el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>

      <el-tab-pane label="定向推送" name="user">
        <el-alert
          title="定向推送按账号投递：在线立即收到；离线暂存 Redis，玩家建立 WebSocket 连接后自动补发，最多保留 200 条 / 7 天。"
          type="success"
          :closable="false"
          show-icon
          style="margin-bottom: 18px"
        />
        <el-form label-width="90px" style="max-width: 640px">
          <el-form-item label="账号 ID">
            <el-input v-model.number="userForm.accountId" placeholder="接收玩家账号 ID" style="width: 220px" />
          </el-form-item>
          <el-form-item label="推送类型">
            <el-select v-model="userForm.type" style="width: 220px">
              <el-option v-for="item in privatePushTypeOptions" :key="item.value" :label="item.label" :value="item.value" />
            </el-select>
          </el-form-item>
          <el-form-item label="标题">
            <el-input v-model="userForm.title" maxlength="128" show-word-limit />
          </el-form-item>
          <el-form-item label="内容">
            <el-input v-model="userForm.content" type="textarea" :rows="4" maxlength="2000" show-word-limit />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" :loading="userSending" @click="sendUser">
              <el-icon><Message /></el-icon>发送定向推送
            </el-button>
          </el-form-item>
        </el-form>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>
