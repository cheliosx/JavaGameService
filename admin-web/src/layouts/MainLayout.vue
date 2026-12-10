<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { authApi } from '@/api'
import { authState, clearSession, hasPermission, setProfile } from '@/store/auth'

const route = useRoute()
const router = useRouter()

const allMenus = [
  { path: '/dashboard', title: '仪表盘', icon: 'Odometer', perm: 'dashboard:view' },
  { path: '/announcements', title: '公告管理', icon: 'Bell', perm: 'announcement:view' },
  { path: '/client-config', title: '客户端配置', icon: 'Setting', perm: 'clientconfig:view' },
  { path: '/servers', title: '区服管理', icon: 'Grid', perm: 'server:view' },
  { path: '/accounts', title: '账号管理', icon: 'User', perm: 'account:view' },
  { path: '/player-roles', title: '角色管理', icon: 'Avatar', perm: 'player:view' },
  { path: '/push', title: '推送中心', icon: 'Promotion', perm: 'push:send' },
  { path: '/mails', title: '邮件管理', icon: 'Message', perm: 'mail:send' },
  { path: '/monitor', title: '服务监控', icon: 'Monitor', perm: 'dashboard:view' },
  { path: '/deploy', title: '发布管理', icon: 'UploadFilled', perm: 'deploy:view' },
  { path: '/admin-users', title: '管理员', icon: 'UserFilled', perm: 'admin:user:view' },
  { path: '/admin-roles', title: '角色权限', icon: 'Lock', perm: 'admin:role:view' },
  { path: '/logs', title: '操作日志', icon: 'Document', perm: 'log:view' }
]

const menus = computed(() => allMenus.filter((menu) => hasPermission(menu.perm)))
const displayName = computed(() => authState.profile?.realName || authState.profile?.username || '管理员')
const roleNames = computed(() => (authState.profile?.roleNames || []).join(' / ') || '未分配角色')
const pageTitle = computed(() => route.meta?.title || '仪表盘')

const passwordVisible = ref(false)
const passwordForm = ref({ oldPassword: '', newPassword: '' })
const passwordSaving = ref(false)

onMounted(async () => {
  try {
    const profile = await authApi.profile()
    setProfile(profile)
  } catch (e) {
    // 拦截器已处理失效登录态
  }
})

async function handleCommand(command) {
  if (command === 'password') {
    passwordForm.value = { oldPassword: '', newPassword: '' }
    passwordVisible.value = true
    return
  }
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    } catch (e) {
      return
    }
    try {
      await authApi.logout()
    } catch (e) {
      // 忽略退出接口异常
    }
    clearSession()
    router.replace('/login')
  }
}

async function submitPassword() {
  if (!passwordForm.value.oldPassword || passwordForm.value.newPassword.length < 8) {
    ElMessage.warning('请填写原密码，新密码至少 8 位')
    return
  }
  passwordSaving.value = true
  try {
    await authApi.changePassword(passwordForm.value)
    ElMessage.success('密码已修改，请重新登录')
    passwordVisible.value = false
    clearSession()
    router.replace('/login')
  } finally {
    passwordSaving.value = false
  }
}
</script>

<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">CG</div>
        <div>
          <div class="brand-name">Chelios Game</div>
          <div class="brand-sub">Operations Console</div>
        </div>
      </div>

      <el-menu
        :default-active="route.path"
        router
        class="side-menu"
        background-color="transparent"
        text-color="#9aa7c2"
        active-text-color="#ffffff"
      >
        <el-menu-item v-for="menu in menus" :key="menu.path" :index="menu.path">
          <el-icon><component :is="menu.icon" /></el-icon>
          <span>{{ menu.title }}</span>
        </el-menu-item>
      </el-menu>

      <div class="sidebar-footer">
        <span class="dot" />
        <span>{{ authState.profile?.username }}</span>
      </div>
    </aside>

    <div class="main-area">
      <header class="topbar">
        <div>
          <div class="page-title">{{ pageTitle }}</div>
          <div class="page-sub">休闲游戏服务器 · 运营控制台</div>
        </div>
        <el-dropdown trigger="click" @command="handleCommand">
          <div class="account-chip">
            <el-avatar :size="34" class="avatar">{{ displayName.slice(0, 1) }}</el-avatar>
            <div class="account-meta">
              <div class="account-name">{{ displayName }}</div>
              <div class="account-role">{{ roleNames }}</div>
            </div>
            <el-icon><ArrowDown /></el-icon>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="password">修改密码</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main class="content">
        <router-view />
      </main>
    </div>

    <el-dialog v-model="passwordVisible" title="修改密码" width="420px">
      <el-form label-width="88px">
        <el-form-item label="原密码">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password />
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="至少 8 位" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="passwordVisible = false">取消</el-button>
        <el-button type="primary" :loading="passwordSaving" @click="submitPassword">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>
