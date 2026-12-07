<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { authApi } from '@/api'
import { setSession } from '@/store/auth'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function submit() {
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const result = await authApi.login(form)
    setSession(result.token, result.profile)
    ElMessage.success(`欢迎回来，${result.profile.realName || result.profile.username}`)
    router.replace(route.query.redirect || '/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-glow glow-a" />
    <div class="login-glow glow-b" />

    <div class="login-layout">
      <section class="login-hero">
        <div class="hero-badge">CHELIOS GAME OPS</div>
        <h1>让每一次运营<br />都有据可依</h1>
        <p class="hero-desc">
          公告触达、区服配置、玩家服务、实时推送与审计留痕，
          一套后台覆盖休闲游戏的日常运营。
        </p>
        <div class="hero-points">
          <div class="point"><el-icon><DataLine /></el-icon><span>实时在线与玩家数据</span></div>
          <div class="point"><el-icon><Promotion /></el-icon><span>WebSocket 即时推送</span></div>
          <div class="point"><el-icon><Lock /></el-icon><span>RBAC 权限与操作审计</span></div>
        </div>
      </section>

      <section class="login-card">
        <h2>管理员登录</h2>
        <p class="login-sub">使用运营后台账号进入控制台</p>
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" @keyup.enter="submit">
          <el-form-item label="用户名" prop="username">
            <el-input v-model="form.username" placeholder="请输入用户名" size="large">
              <template #prefix><el-icon><User /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-form-item label="密码" prop="password">
            <el-input v-model="form.password" type="password" show-password placeholder="请输入密码" size="large">
              <template #prefix><el-icon><Key /></el-icon></template>
            </el-input>
          </el-form-item>
          <el-button type="primary" size="large" class="login-button" :loading="loading" @click="submit">
            进入控制台
          </el-button>
        </el-form>
        <div class="login-tip">首次部署默认账号见 README，登录后请立即修改密码</div>
      </section>
    </div>
  </div>
</template>
