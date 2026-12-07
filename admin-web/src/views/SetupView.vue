<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { setupApi } from '@/api/setup'

const loading = ref(false)
const testing = ref('')
const done = ref(false)
const result = ref(null)
const statusChecked = ref(false)

const form = reactive({
  token: '',
  admin: { username: '', password: '', confirm: '', realName: '超级管理员' },
  mysql: { host: '127.0.0.1', port: 3306, database: 'chelios', username: 'chelios', password: '' },
  redis: { host: '127.0.0.1', port: 6379, password: '', database: 0 },
  email: {
    enabled: false,
    host: '',
    port: 465,
    username: '',
    password: '',
    from: '',
    toText: '',
    encryption: 'SSL'
  },
  services: {
    javaCommand: 'java',
    workDir: '.',
    loginJar: 'login-server/target/login-server.jar',
    gameJar: 'game-server/target/game-server.jar',
    pushJar: 'push-server/target/push-server.jar'
  }
})

function emailPayload() {
  return {
    enabled: form.email.enabled,
    host: form.email.host,
    port: form.email.port,
    username: form.email.username,
    password: form.email.password,
    from: form.email.from,
    to: form.email.toText.split(/[,;\s]+/).filter(Boolean),
    encryption: form.email.encryption
  }
}

async function test(kind) {
  if (!form.token) {
    ElMessage.warning('请先填写启动控制台打印的初始化令牌')
    return
  }
  testing.value = kind
  try {
    if (kind === 'mysql') {
      await setupApi.testMysql(form.mysql, form.token)
    } else if (kind === 'redis') {
      await setupApi.testRedis(form.redis, form.token)
    } else {
      await setupApi.testEmail(emailPayload(), form.token)
    }
    ElMessage.success(kind === 'email' ? '测试邮件已发送' : '连接成功')
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    testing.value = ''
  }
}

async function submit() {
  if (!form.token) {
    ElMessage.warning('请填写初始化令牌')
    return
  }
  if (!/^[A-Za-z0-9_]{4,32}$/.test(form.admin.username)) {
    ElMessage.warning('管理员用户名需为 4-32 位字母、数字或下划线')
    return
  }
  if (form.admin.password.length < 8 || form.admin.password.length > 32) {
    ElMessage.warning('管理员密码需为 8-32 位')
    return
  }
  if (form.admin.password !== form.admin.confirm) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  if (!form.mysql.host || !form.mysql.database || !form.mysql.username) {
    ElMessage.warning('请完整填写 MySQL 配置')
    return
  }
  if (!form.redis.host) {
    ElMessage.warning('请填写 Redis 地址')
    return
  }
  if (form.email.enabled) {
    const email = emailPayload()
    if (!email.host || !email.from || email.to.length === 0) {
      ElMessage.warning('启用邮件告警时，请填写 SMTP 地址、发件人与收件人')
      return
    }
  }

  loading.value = true
  try {
    const payload = {
      admin: {
        username: form.admin.username,
        password: form.admin.password,
        realName: form.admin.realName
      },
      mysql: form.mysql,
      redis: form.redis,
      email: emailPayload(),
      services: form.services
    }
    result.value = await setupApi.complete(payload, form.token)
    done.value = true
  } catch (e) {
    ElMessage.error(e.message)
  } finally {
    loading.value = false
  }
}

onMounted(async () => {
  try {
    const status = await setupApi.status()
    if (status?.initialized) {
      done.value = true
    }
  } catch (e) {
    // 状态读取失败时仍展示表单，提交时再提示具体错误
  } finally {
    statusChecked.value = true
  }
})
</script>

<template>
  <div class="setup-shell">
    <div class="setup-orb orb-one" />
    <div class="setup-orb orb-two" />

    <div class="setup-panel">
      <div class="brand-row">
        <div class="brand-mark">CG</div>
        <div>
          <div class="brand-title">Chelios Game Ops</div>
          <div class="brand-sub">首次初始化</div>
        </div>
      </div>

      <template v-if="!done">
        <div class="headline">
          <h1>先把后台，安顿好</h1>
          <p>配置管理员、数据库、缓存与告警邮箱。保存后重启 admin-server，即可进入完整运营后台。</p>
        </div>

        <el-alert
          type="warning"
          :closable="false"
          show-icon
          title="初始化令牌在 admin-server 启动控制台打印，仅本次启动有效。"
          class="tip"
        />

        <el-form label-position="top" class="setup-form">
          <div class="section">
            <div class="section-title">01 · 初始化令牌</div>
            <el-form-item label="控制台令牌">
              <el-input v-model="form.token" placeholder="查看 admin-server 启动日志中的“后台首次初始化令牌”" />
            </el-form-item>
          </div>

          <div class="section">
            <div class="section-title">02 · 管理员账号</div>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="用户名">
                  <el-input v-model="form.admin.username" placeholder="4-32 位字母、数字或下划线" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="密码">
                  <el-input v-model="form.admin.password" type="password" show-password placeholder="至少 8 位" />
                </el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="确认密码">
                  <el-input v-model="form.admin.confirm" type="password" show-password />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item label="显示名称">
              <el-input v-model="form.admin.realName" />
            </el-form-item>
          </div>

          <div class="section">
            <div class="section-title">03 · MySQL</div>
            <el-row :gutter="16">
              <el-col :span="10">
                <el-form-item label="地址"><el-input v-model="form.mysql.host" /></el-form-item>
              </el-col>
              <el-col :span="4">
                <el-form-item label="端口"><el-input-number v-model="form.mysql.port" :min="1" :max="65535" controls-position="right" /></el-form-item>
              </el-col>
              <el-col :span="10">
                <el-form-item label="数据库"><el-input v-model="form.mysql.database" placeholder="不存在时自动创建" /></el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="10">
                <el-form-item label="用户名"><el-input v-model="form.mysql.username" /></el-form-item>
              </el-col>
              <el-col :span="10">
                <el-form-item label="密码"><el-input v-model="form.mysql.password" type="password" show-password /></el-form-item>
              </el-col>
              <el-col :span="4" class="test-col">
                <el-button :loading="testing === 'mysql'" @click="test('mysql')">测试连接</el-button>
              </el-col>
            </el-row>
          </div>

          <div class="section">
            <div class="section-title">04 · Redis</div>
            <el-row :gutter="16">
              <el-col :span="10">
                <el-form-item label="地址"><el-input v-model="form.redis.host" /></el-form-item>
              </el-col>
              <el-col :span="4">
                <el-form-item label="端口"><el-input-number v-model="form.redis.port" :min="1" :max="65535" controls-position="right" /></el-form-item>
              </el-col>
              <el-col :span="6">
                <el-form-item label="DB"><el-input-number v-model="form.redis.database" :min="0" :max="15" controls-position="right" /></el-form-item>
              </el-col>
              <el-col :span="4" class="test-col">
                <el-button :loading="testing === 'redis'" @click="test('redis')">测试连接</el-button>
              </el-col>
            </el-row>
            <el-form-item label="密码"><el-input v-model="form.redis.password" type="password" show-password /></el-form-item>
          </div>

          <div class="section">
            <div class="section-title">
              05 · 邮件告警
              <el-switch v-model="form.email.enabled" active-text="启用" />
            </div>
            <template v-if="form.email.enabled">
              <el-row :gutter="16">
                <el-col :span="10">
                  <el-form-item label="SMTP 地址"><el-input v-model="form.email.host" placeholder="smtp.example.com" /></el-form-item>
                </el-col>
                <el-col :span="4">
                  <el-form-item label="端口"><el-input-number v-model="form.email.port" :min="1" :max="65535" controls-position="right" /></el-form-item>
                </el-col>
                <el-col :span="10">
                  <el-form-item label="加密方式">
                    <el-select v-model="form.email.encryption">
                      <el-option label="SSL" value="SSL" />
                      <el-option label="STARTTLS" value="STARTTLS" />
                      <el-option label="不加密" value="NONE" />
                    </el-select>
                  </el-form-item>
                </el-col>
              </el-row>
              <el-row :gutter="16">
                <el-col :span="10">
                  <el-form-item label="SMTP 用户名"><el-input v-model="form.email.username" /></el-form-item>
                </el-col>
                <el-col :span="10">
                  <el-form-item label="SMTP 密码"><el-input v-model="form.email.password" type="password" show-password /></el-form-item>
                </el-col>
                <el-col :span="4" class="test-col">
                  <el-button :loading="testing === 'email'" @click="test('email')">测试邮件</el-button>
                </el-col>
              </el-row>
              <el-row :gutter="16">
                <el-col :span="10">
                  <el-form-item label="发件人"><el-input v-model="form.email.from" /></el-form-item>
                </el-col>
                <el-col :span="14">
                  <el-form-item label="收件人（逗号分隔）"><el-input v-model="form.email.toText" /></el-form-item>
                </el-col>
              </el-row>
            </template>
          </div>

          <div class="section">
            <div class="section-title">06 · 本机服务路径</div>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="Java 命令"><el-input v-model="form.services.javaCommand" /></el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="工作目录"><el-input v-model="form.services.workDir" /></el-form-item>
              </el-col>
            </el-row>
            <el-row :gutter="16">
              <el-col :span="8">
                <el-form-item label="登录服 jar"><el-input v-model="form.services.loginJar" /></el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="游戏服 jar"><el-input v-model="form.services.gameJar" /></el-form-item>
              </el-col>
              <el-col :span="8">
                <el-form-item label="推送服 jar"><el-input v-model="form.services.pushJar" /></el-form-item>
              </el-col>
            </el-row>
          </div>

          <el-button type="primary" size="large" class="submit" :loading="loading" @click="submit">
            保存配置并初始化
          </el-button>
          <div class="restart-hint">保存成功后需要重启一次 admin-server，重启后进入登录页。</div>
        </el-form>
      </template>

      <div v-else class="done">
        <el-result icon="success" title="初始化配置已保存">
          <template #sub-title>
            <p>{{ result?.message || '请重启 admin-server 以加载新配置。' }}</p>
            <p class="done-note">数据库迁移与管理员账号已准备完成。</p>
          </template>
        </el-result>
        <div class="command">java -jar admin-server/target/admin-server.jar</div>
        <p class="done-note">重启后访问 <code>/#/login</code>，使用向导中设置的管理员账号登录。</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.setup-shell {
  min-height: 100vh;
  padding: 48px 20px;
  background: radial-gradient(circle at 12% 8%, #1e3a8a 0, transparent 35%),
    radial-gradient(circle at 84% 92%, #0f766e 0, transparent 38%),
    linear-gradient(135deg, #060b18, #0b1225 55%, #0f172a);
  color: #e7edf9;
  position: relative;
  overflow: hidden;
}
.setup-orb { position: absolute; border-radius: 50%; filter: blur(10px); opacity: 0.5; }
.orb-one { width: 320px; height: 320px; top: -90px; right: 8%; background: #2563eb55; }
.orb-two { width: 260px; height: 260px; bottom: -80px; left: 4%; background: #14b8a655; }
.setup-panel { position: relative; max-width: 1060px; margin: 0 auto; background: rgba(11, 19, 36, 0.82); border: 1px solid rgba(148, 163, 184, 0.18); border-radius: 24px; padding: 36px 40px 30px; box-shadow: 0 32px 80px rgba(2, 6, 23, 0.55); backdrop-filter: blur(18px); }
.brand-row { display: flex; gap: 12px; align-items: center; }
.brand-mark { width: 42px; height: 42px; border-radius: 12px; display: grid; place-items: center; font-weight: 800; background: linear-gradient(135deg, #38bdf8, #6366f1); color: #06101f; }
.brand-title { font-weight: 700; letter-spacing: 0.3px; }
.brand-sub { font-size: 12px; color: #8ea1c4; }
.headline h1 { font-size: 30px; margin: 26px 0 8px; letter-spacing: 0.5px; }
.headline p { color: #9fb0cd; margin: 0 0 20px; line-height: 1.7; }
.tip { margin-bottom: 18px; }
.section { border-top: 1px solid rgba(148, 163, 184, 0.12); padding: 20px 0 6px; margin-top: 10px; }
.section-title { display: flex; align-items: center; justify-content: space-between; color: #c7d6f0; font-weight: 600; margin-bottom: 14px; letter-spacing: 0.4px; }
.setup-form :deep(.el-form-item__label) { color: #a9bad7; }
.setup-form :deep(.el-input__wrapper),
.setup-form :deep(.el-select__wrapper) {
  background: rgba(2, 6, 23, 0.55);
  box-shadow: 0 0 0 1px #334155 inset;
}
.setup-form :deep(.el-input__inner) { color: #e7edf9; }
.setup-form :deep(.el-input__inner::placeholder) { color: #64748b; }
.setup-form :deep(.el-input-number) { width: 100%; }
.setup-form :deep(.el-input-number__decrease),
.setup-form :deep(.el-input-number__increase) { background: transparent; color: #94a3b8; }
.setup-form :deep(.el-select__placeholder) { color: #cbd5e1; }
.test-col { display: flex; align-items: flex-end; padding-bottom: 20px; }
.submit { width: 100%; margin-top: 18px; height: 46px; border: 0; background: linear-gradient(135deg, #38bdf8, #6366f1); color: #06101f; font-weight: 700; }
.restart-hint { color: #8296b7; text-align: center; font-size: 12px; margin-top: 10px; }
.done { padding: 40px 20px; text-align: center; }
.done-note { color: #8ea1c4; font-size: 13px; }
.command { margin: 16px auto; max-width: 520px; background: #0a1020; border: 1px solid #1e293b; border-radius: 10px; padding: 12px 16px; color: #7dd3fc; font-family: Consolas, monospace; }
</style>
