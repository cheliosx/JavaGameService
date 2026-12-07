<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminUserApi, metaApi } from '@/api'
import { authState, hasPermission } from '@/store/auth'
import { formatDateTime } from '@/utils/format'

const roles = ref([])
const list = ref([])
const total = ref(0)
const loading = ref(false)
const query = reactive({ page: 1, size: 20, keyword: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const editingId = ref(null)
const form = reactive({
  username: '',
  password: '',
  realName: '',
  status: 1,
  roleIds: []
})

const resetVisible = ref(false)
const resetSaving = ref(false)
const resetTarget = ref(null)
const resetPassword = ref('')

async function load() {
  loading.value = true
  try {
    const result = await adminUserApi.list({ ...query })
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
  roles.value = await metaApi.adminRoles()
  load()
})

function openCreate() {
  editingId.value = null
  Object.assign(form, { username: '', password: '', realName: '', status: 1, roleIds: [] })
  dialogVisible.value = true
}

function openEdit(row) {
  editingId.value = row.user.id
  Object.assign(form, {
    username: row.user.username,
    password: '',
    realName: row.user.realName,
    status: row.user.status,
    roleIds: [...(row.roleIds || [])]
  })
  dialogVisible.value = true
}

async function submit() {
  if (!editingId.value) {
    if (!form.username.trim()) {
      ElMessage.warning('请输入用户名')
      return
    }
    if (form.password.length < 8) {
      ElMessage.warning('密码至少 8 位')
      return
    }
  }
  if (!form.roleIds.length) {
    ElMessage.warning('至少选择一个角色')
    return
  }
  saving.value = true
  try {
    if (editingId.value) {
      await adminUserApi.update(editingId.value, {
        realName: form.realName,
        status: form.status,
        roleIds: form.roleIds
      })
      ElMessage.success('管理员已更新')
    } else {
      await adminUserApi.create({
        username: form.username.trim(),
        password: form.password,
        realName: form.realName,
        roleIds: form.roleIds
      })
      ElMessage.success('管理员已创建')
    }
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

function openReset(row) {
  resetTarget.value = row
  resetPassword.value = ''
  resetVisible.value = true
}

async function submitReset() {
  if (resetPassword.value.length < 8) {
    ElMessage.warning('密码至少 8 位')
    return
  }
  resetSaving.value = true
  try {
    await adminUserApi.resetPassword(resetTarget.value.user.id, resetPassword.value)
    ElMessage.success('密码已重置')
    resetVisible.value = false
  } finally {
    resetSaving.value = false
  }
}

async function remove(row) {
  await ElMessageBox.confirm(`确定删除管理员「${row.user.username}」？`, '删除确认', { type: 'warning' })
  await adminUserApi.remove(row.user.id)
  ElMessage.success('已删除')
  load()
}
</script>

<template>
  <div class="panel">
    <div class="page-toolbar">
      <div class="toolbar-left">
        <el-input v-model="query.keyword" placeholder="用户名 / 姓名" clearable style="width: 220px" @keyup.enter="search" />
        <el-button type="primary" @click="search">查询</el-button>
      </div>
      <div class="toolbar-right">
        <el-button v-if="hasPermission('admin:user:create')" type="primary" @click="openCreate">
          <el-icon><Plus /></el-icon>新建管理员
        </el-button>
      </div>
    </div>

    <el-table v-loading="loading" :data="list" empty-text="暂无管理员">
      <el-table-column prop="user.id" label="ID" width="70" />
      <el-table-column prop="user.username" label="用户名" width="150" />
      <el-table-column prop="user.realName" label="姓名" width="140" />
      <el-table-column label="角色" min-width="200">
        <template #default="{ row }">
          <el-tag v-for="name in row.roleNames" :key="name" effect="plain" style="margin-right: 6px">
            {{ name }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.user.status === 1 ? 'success' : 'info'" effect="plain">
            {{ row.user.status === 1 ? '正常' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="最后登录" width="180">
        <template #default="{ row }">{{ formatDateTime(row.user.lastLoginAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="230" fixed="right">
        <template #default="{ row }">
          <el-button v-if="hasPermission('admin:user:update')" text type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="hasPermission('admin:user:update')" text type="warning" @click="openReset(row)">重置密码</el-button>
          <el-button
            v-if="hasPermission('admin:user:delete') && row.user.id !== authState.profile?.id"
            text
            type="danger"
            @click="remove(row)"
          >
            删除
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

  <el-dialog v-model="dialogVisible" :title="editingId ? '编辑管理员' : '新建管理员'" width="520px">
    <el-form label-width="90px">
      <el-form-item label="用户名" required>
        <el-input v-model="form.username" :disabled="!!editingId" maxlength="32" />
      </el-form-item>
      <el-form-item v-if="!editingId" label="初始密码" required>
        <el-input v-model="form.password" type="password" show-password placeholder="至少 8 位" />
      </el-form-item>
      <el-form-item label="姓名">
        <el-input v-model="form.realName" maxlength="64" />
      </el-form-item>
      <el-form-item label="角色" required>
        <el-select v-model="form.roleIds" multiple style="width: 100%">
          <el-option v-for="role in roles" :key="role.id" :label="`${role.name}（${role.code}）`" :value="role.id" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="editingId" label="状态">
        <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="正常" inactive-text="禁用" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialogVisible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="resetVisible" title="重置密码" width="420px">
    <el-form label-width="80px">
      <el-form-item label="管理员">
        <span>{{ resetTarget?.user?.username }}</span>
      </el-form-item>
      <el-form-item label="新密码">
        <el-input v-model="resetPassword" type="password" show-password placeholder="至少 8 位" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="resetVisible = false">取消</el-button>
      <el-button type="primary" :loading="resetSaving" @click="submitReset">确定</el-button>
    </template>
  </el-dialog>
</template>
