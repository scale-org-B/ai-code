<template>
  <main id="userLoginPage">
    <section class="login-hero">
      <p class="eyebrow">AI Code Workspace</p>
      <h1>让想法快速变成可运行应用。</h1>
      <p class="hero-copy">
        输入邮箱获取验证码，登录后即可继续创建、协作和管理你的 AI 应用。
      </p>
    </section>

    <section class="login-card" aria-label="登录表单">
      <div class="card-header">
        <span class="status-dot"></span>
        <span>安全登录</span>
      </div>

      <a-form
        :model="formState"
        name="login"
        autocomplete="off"
        class="login-form"
        @finish="handleSubmit"
      >
        <a-form-item
          name="userAccount"
          :rules="[
            { required: true, message: '请输入邮箱' },
            { type: 'email', message: '请输入正确的邮箱格式' },
          ]"
        >
          <a-input
            v-model:value="formState.userAccount"
            placeholder="name@example.com"
            size="large"
            class="form-input"
          />
        </a-form-item>

        <a-form-item
          name="verifyCode"
          :rules="[
            { required: true, message: '请输入验证码' },
            { len: 6, message: '验证码为 6 位数字' },
          ]"
        >
          <div class="verify-code-row">
            <a-input
              v-model:value="formState.verifyCode"
              placeholder="6 位验证码"
              size="large"
              class="form-input"
              :maxlength="6"
            />
            <a-button
              type="primary"
              size="large"
              class="send-code-btn"
              :loading="sendingCode"
              :disabled="!canSendCode || countdown > 0"
              @click="handleSendVerifyCode"
            >
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </a-button>
          </div>
        </a-form-item>

        <a-form-item>
          <a-button
            type="primary"
            html-type="submit"
            size="large"
            class="login-btn"
            :loading="loading"
          >
            进入工作台
          </a-button>
        </a-form-item>
      </a-form>

      <p class="login-tip">首次登录会自动创建账号。自托管模式会自动填入验证码。</p>
    </section>
  </main>
</template>

<script lang="ts" setup>
import { computed, onUnmounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { sendVerifyCode, userLogin } from '@/api/userController.ts'
import { useLoginUserStore } from '@/stores/loginUser.ts'

const formState = reactive({
  userAccount: '',
  verifyCode: '',
})

const router = useRouter()
const loginUserStore = useLoginUserStore()
const loading = ref(false)
const sendingCode = ref(false)
const countdown = ref(0)
let countdownTimer: ReturnType<typeof setInterval> | null = null

const canSendCode = computed(() => /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formState.userAccount))

const handleSendVerifyCode = async () => {
  if (!canSendCode.value || countdown.value > 0) {
    return
  }

  sendingCode.value = true
  try {
    const res = await sendVerifyCode({
      userId: 0,
      email: formState.userAccount,
    })

    if (res.data.code === 0) {
      const verifyCode = res.data.data
      if (/^\d{6}$/.test(verifyCode || '')) {
        formState.verifyCode = verifyCode as string
        message.success('验证码已生成，并已自动填入', 1.2)
      } else {
        message.success('验证码已发送到你的邮箱', 1.2)
      }
      startCountdown()
    } else {
      message.error(`发送验证码失败：${res.data.message}`)
    }
  } catch (error) {
    message.error('发送验证码失败，请稍后重试')
  } finally {
    sendingCode.value = false
  }
}

const startCountdown = () => {
  countdown.value = 60
  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0 && countdownTimer) {
      clearInterval(countdownTimer)
      countdownTimer = null
    }
  }, 1000)
}

const handleSubmit = async (values: any) => {
  loading.value = true
  try {
    const res = await userLogin({
      userAccount: values.userAccount,
      verifyCode: values.verifyCode,
    })

    if (res.data.code === 0 && res.data.data) {
      await loginUserStore.fetchLoginUser()
      message.success('登录成功', 1)
      router.push({
        path: '/',
        replace: true,
      })
    } else {
      message.error(`登录失败：${res.data.message}`)
    }
  } catch (error) {
    message.error('登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped>
#userLoginPage {
  position: relative;
  display: grid;
  min-height: calc(100vh - 64px);
  grid-template-columns: minmax(0, 1.1fr) minmax(360px, 440px);
  gap: 56px;
  align-items: center;
  padding: 88px clamp(24px, 8vw, 128px);
  overflow: hidden;
  color: var(--app-text);
  background:
    radial-gradient(circle at 16% 20%, rgba(72, 113, 255, 0.2), transparent 28%),
    radial-gradient(circle at 84% 18%, rgba(107, 227, 255, 0.14), transparent 26%),
    radial-gradient(circle at 50% 92%, rgba(255, 255, 255, 0.08), transparent 30%),
    #050609;
}

#userLoginPage::before {
  position: absolute;
  inset: 0;
  pointer-events: none;
  content: "";
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 72px 72px;
  mask-image: radial-gradient(circle at center, black, transparent 74%);
}

.login-hero,
.login-card {
  position: relative;
  z-index: 1;
}

.eyebrow {
  display: inline-flex;
  padding: 8px 14px;
  margin: 0 0 22px;
  color: var(--app-accent);
  letter-spacing: 0.12em;
  text-transform: uppercase;
  border: 1px solid rgba(120, 170, 255, 0.24);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.05);
}

.login-hero h1 {
  max-width: 720px;
  margin: 0;
  font-size: clamp(48px, 7vw, 92px);
  font-weight: 700;
  line-height: 0.98;
  letter-spacing: -0.06em;
}

.hero-copy {
  max-width: 560px;
  margin: 28px 0 0;
  color: var(--app-muted);
  font-size: 18px;
  line-height: 1.8;
}

.login-card {
  padding: 28px;
  border: 1px solid var(--app-border);
  border-radius: 28px;
  background: rgba(12, 14, 20, 0.78);
  box-shadow: 0 28px 100px rgba(0, 0, 0, 0.46);
  backdrop-filter: blur(22px);
}

.card-header {
  display: flex;
  gap: 10px;
  align-items: center;
  margin-bottom: 28px;
  color: var(--app-muted);
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #76f7bf;
  box-shadow: 0 0 18px rgba(118, 247, 191, 0.72);
}

.login-form {
  margin-bottom: 18px;
}

.form-input {
  height: 48px;
  color: var(--app-text);
  border-color: var(--app-border);
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.055);
}

.form-input:hover,
.form-input:focus,
.form-input:focus-within {
  border-color: rgba(128, 178, 255, 0.52);
  background: rgba(255, 255, 255, 0.08);
  box-shadow: none;
}

.form-input :deep(input) {
  color: var(--app-text);
  background: transparent;
}

.form-input :deep(input::placeholder) {
  color: rgba(236, 241, 255, 0.42);
}

.verify-code-row {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 128px;
  gap: 12px;
}

.send-code-btn,
.login-btn {
  height: 48px;
  border: 0;
  border-radius: 14px;
  box-shadow: none;
}

.send-code-btn {
  color: var(--app-text);
  background: rgba(255, 255, 255, 0.1);
}

.send-code-btn:hover:not(:disabled) {
  color: var(--app-text);
  background: rgba(255, 255, 255, 0.16);
}

.login-btn {
  width: 100%;
  color: #050609;
  font-weight: 700;
  background: linear-gradient(135deg, #ffffff, #b9d2ff);
}

.login-btn:hover {
  color: #050609;
  background: linear-gradient(135deg, #ffffff, #d8e5ff);
}

.login-tip {
  margin: 0;
  color: var(--app-muted);
  font-size: 13px;
  line-height: 1.7;
}

:deep(.ant-form-item-explain-error) {
  color: #ff8e8e;
}

@media (max-width: 860px) {
  #userLoginPage {
    grid-template-columns: 1fr;
    gap: 34px;
    padding: 48px 20px;
  }

  .login-hero h1 {
    font-size: clamp(42px, 14vw, 68px);
  }
}

@media (max-width: 480px) {
  .verify-code-row {
    grid-template-columns: 1fr;
  }
}
</style>
