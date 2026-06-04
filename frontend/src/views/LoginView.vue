<template>
  <section class="auth-layout">
    <div class="auth-intro card">
      <p class="eyebrow">患者入口</p>
      <h1>登录后即可管理就诊人并完成预约</h1>
      <p>支持手机号或邮箱注册登录。预约、取消和记录查询都需要登录。</p>
    </div>

    <div class="auth-panel card">
      <div class="tabs">
        <button :class="{ active: mode === 'login' }" type="button" @click="mode = 'login'">登录</button>
        <button :class="{ active: mode === 'register' }" type="button" @click="mode = 'register'">注册</button>
      </div>

      <form v-if="mode === 'login'" class="form-stack" @submit.prevent="submitLogin">
        <label>
          手机号或邮箱
          <input v-model.trim="loginForm.account" required placeholder="请输入手机号或邮箱" />
        </label>
        <label>
          密码
          <input v-model="loginForm.password" required minlength="6" type="password" placeholder="请输入密码" />
        </label>
        <button class="primary-button" type="submit" :disabled="loading">登录</button>
      </form>

      <form v-else class="form-stack" @submit.prevent="submitRegister">
        <label>
          手机号
          <input v-model.trim="registerForm.phone" placeholder="手机号或邮箱至少填写一项" />
        </label>
        <label>
          邮箱
          <input v-model.trim="registerForm.email" type="email" placeholder="name@example.com" />
        </label>
        <label>
          密码
          <input v-model="registerForm.password" required minlength="6" type="password" placeholder="至少 6 位" />
        </label>
        <button class="primary-button" type="submit" :disabled="loading">注册并登录</button>
      </form>

      <p v-if="message" class="message error">{{ message }}</p>
    </div>
  </section>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { api, setAuth } from '../api';
import { showError } from '../utils';

const route = useRoute();
const router = useRouter();
const mode = ref<'login' | 'register'>('login');
const loading = ref(false);
const message = ref('');
const loginForm = reactive({ account: '', password: '' });
const registerForm = reactive({ phone: '', email: '', password: '' });

async function submitLogin() {
  await submit(async () => api.login(loginForm));
}

async function submitRegister() {
  await submit(async () => api.register(registerForm));
}

async function submit(action: () => Promise<ReturnType<typeof api.login> extends Promise<infer T> ? T : never>) {
  try {
    loading.value = true;
    message.value = '';
    const auth = await action();
    setAuth(auth);
    router.push((route.query.redirect as string) || '/departments');
  } catch (error) {
    message.value = showError(error);
  } finally {
    loading.value = false;
  }
}
</script>
