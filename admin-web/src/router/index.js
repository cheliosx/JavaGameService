import { createRouter, createWebHashHistory } from 'vue-router'
import { authState, hasPermission } from '@/store/auth'
import { setupApi } from '@/api/setup'

const routes = [
  {
    path: '/setup',
    name: 'setup',
    component: () => import('@/views/SetupView.vue'),
    meta: { title: '初始化配置' }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('@/views/LoginView.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('@/views/DashboardView.vue'),
        meta: { title: '仪表盘', perm: 'dashboard:view' }
      },
      {
        path: 'announcements',
        name: 'announcements',
        component: () => import('@/views/AnnouncementsView.vue'),
        meta: { title: '公告管理', perm: 'announcement:view' }
      },
      {
        path: 'client-config',
        name: 'client-config',
        component: () => import('@/views/ClientConfigView.vue'),
        meta: { title: '客户端配置', perm: 'clientconfig:view' }
      },
      {
        path: 'servers',
        name: 'servers',
        component: () => import('@/views/ServersView.vue'),
        meta: { title: '区服管理', perm: 'server:view' }
      },
      {
        path: 'accounts',
        name: 'accounts',
        component: () => import('@/views/AccountsView.vue'),
        meta: { title: '账号管理', perm: 'account:view' }
      },
      {
        path: 'player-roles',
        name: 'player-roles',
        component: () => import('@/views/PlayerRolesView.vue'),
        meta: { title: '角色管理', perm: 'player:view' }
      },
      {
        path: 'push',
        name: 'push',
        component: () => import('@/views/PushCenterView.vue'),
        meta: { title: '推送中心', perm: 'push:send' }
      },
      {
        path: 'mails',
        name: 'mails',
        component: () => import('@/views/MailsView.vue'),
        meta: { title: '邮件管理', perm: 'mail:send' }
      },
      {
        path: 'monitor',
        name: 'monitor',
        component: () => import('@/views/ServiceMonitorView.vue'),
        meta: { title: '服务监控', perm: 'dashboard:view' }
      },
      {
        path: 'deploy',
        name: 'deploy',
        component: () => import('@/views/DeployView.vue'),
        meta: { title: '发布管理', perm: 'deploy:view' }
      },
      {
        path: 'admin-users',
        name: 'admin-users',
        component: () => import('@/views/AdminUsersView.vue'),
        meta: { title: '管理员', perm: 'admin:user:view' }
      },
      {
        path: 'admin-roles',
        name: 'admin-roles',
        component: () => import('@/views/AdminRolesView.vue'),
        meta: { title: '角色权限', perm: 'admin:role:view' }
      },
      {
        path: 'logs',
        name: 'logs',
        component: () => import('@/views/LogsView.vue'),
        meta: { title: '操作日志', perm: 'log:view' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/dashboard' }
]

const router = createRouter({
  history: createWebHashHistory(),
  routes
})

let setupCache = null

async function setupState() {
  if (!setupCache) {
    try {
      setupCache = await setupApi.status()
    } catch (e) {
      setupCache = { required: false, mode: 'normal' }
    }
  }
  return setupCache
}

router.beforeEach(async (to) => {
  const setup = await setupState()
  if (setup.mode === 'setup') {
    return to.path === '/setup' ? true : '/setup'
  }
  if (to.path === '/setup') {
    return authState.token ? '/dashboard' : '/login'
  }
  if (to.path === '/login') {
    return authState.token ? '/dashboard' : true
  }
  if (!authState.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta?.perm && !hasPermission(to.meta.perm)) {
    return '/dashboard'
  }
  return true
})

router.afterEach((to) => {
  document.title = `${to.meta?.title || '后台'} · Chelios Game Ops`
})

export default router
