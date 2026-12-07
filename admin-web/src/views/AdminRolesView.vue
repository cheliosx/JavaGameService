<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminRoleApi } from '@/api'
import { hasPermission } from '@/store/auth'

const roles = ref([])
const permissions = ref([])
const loading = ref(false)

const dialogVisible = ref(false)
const saving = ref(false)
const currentRole = ref(null)
const selected = ref([])

const moduleLabels = {
  dashboard: '仪表盘',
  announcement: '公告',
  server: '区服',
  account: '账号',
  player: '角色',
  admin: '管理员',
  push: '推送',
  mail: '邮件',
  log: '日志'
}

const grouped = computed(() => {
  const map = new Map()
  for (const permission of permissions.value) {
    if (!map.has(permission.module)) {
      map.set(permission.module, [])
    }
    map.get(permission.module).push(permission)
  }
  return [...map.entries()].map(([module, items]) => ({
    module,
    label: moduleLabels[module] || module,
    items
  }))
})

async function load() {
  loading.value = true
  try {
    const [roleList, permissionList] = await Promise.all([
      adminRoleApi.list(),
      adminRoleApi.permissions()
    ])
    roles.value = roleList
    permissions.value = permissionList
  } finally {
    loading.value = false
  }
}

onMounted(load)

function openEdit(row) {
  currentRole.value = row.role
  selected.value = [...(row.permissionIds || [])]
  dialogVisible.value = true
}

function selectAll() {
  selected.value = permissions.value.map((item) => item.id)
}

function clearAll() {
  selected.value = []
}

async function submit() {
  if (!selected.value.length) {
    ElMessage.warning('至少选择一个权限')
    return
  }
  saving.value = true
  try {
    await adminRoleApi.updatePermissions(currentRole.value.id, selected.value)
    ElMessage.success('角色权限已更新，相关管理员将立即生效')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div class="panel">
    <el-alert
      title="超级管理员拥有全部权限且不可修改；其他角色调整后，管理员权限快照会立即刷新。"
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom: 18px"
    />
    <el-table v-loading="loading" :data="roles" empty-text="暂无角色">
      <el-table-column prop="role.id" label="ID" width="70" />
      <el-table-column prop="role.name" label="角色名" width="140" />
      <el-table-column prop="role.code" label="角色编码" width="160" />
      <el-table-column prop="role.description" label="说明" min-width="220" show-overflow-tooltip />
      <el-table-column label="管理员数" width="100">
        <template #default="{ row }">{{ row.userCount }}</template>
      </el-table-column>
      <el-table-column label="权限数" width="100">
        <template #default="{ row }">{{ row.permissionIds?.length || 0 }}</template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="hasPermission('admin:role:update') && row.role.code !== 'SUPER_ADMIN'"
            text
            type="primary"
            @click="openEdit(row)"
          >
            配置权限
          </el-button>
          <span v-else class="muted">固定权限</span>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <el-dialog v-model="dialogVisible" :title="`配置权限 · ${currentRole?.name || ''}`" width="720px">
    <div class="page-toolbar" style="margin-bottom: 12px">
      <span class="muted">勾选该角色可访问的权限点</span>
      <div>
        <el-button size="small" @click="selectAll">全选</el-button>
        <el-button size="small" @click="clearAll">清空</el-button>
      </div>
    </div>
    <el-checkbox-group v-model="selected">
      <div v-for="group in grouped" :key="group.module" class="permission-group">
        <div class="permission-group-title">{{ group.label }}</div>
        <div class="permission-items">
          <el-checkbox v-for="item in group.items" :key="item.id" :value="item.id">
            {{ item.name }}
          </el-checkbox>
        </div>
      </div>
    </el-checkbox-group>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.permission-group {
  border-top: 1px solid var(--line);
  padding: 12px 0;
}

.permission-group-title {
  font-size: 13px;
  font-weight: 600;
  color: #40506e;
  margin-bottom: 8px;
}

.permission-items {
  display: flex;
  flex-wrap: wrap;
  gap: 4px 18px;
}
</style>
