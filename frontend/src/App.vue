<template>
  <div class="app-shell">
    <header class="topbar">
      <RouterLink class="brand" to="/departments">
        <span>在线挂号系统</span>
      </RouterLink>
      <nav class="nav-links">
        <RouterLink to="/departments">科室</RouterLink>
        <RouterLink to="/patients">就诊人</RouterLink>
        <RouterLink to="/appointments">我的预约</RouterLink>
      </nav>
      <div class="user-area">
        <span v-if="loggedIn" class="user-label">{{ userLabel }}</span>
        <button v-if="loggedIn" class="text-button" type="button" @click="logout">退出</button>
        <RouterLink v-else class="primary-link" to="/login">登录/注册</RouterLink>
      </div>
    </header>

    <main class="page-container">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watchEffect } from 'vue';
import { RouterLink, RouterView, useRouter } from 'vue-router';
import { clearAuth, getCurrentUserLabel, isLoggedIn } from './api';

const router = useRouter();
const authVersion = ref(0);
const loggedIn = computed(() => {
  authVersion.value;
  return isLoggedIn();
});
const userLabel = computed(() => {
  authVersion.value;
  return getCurrentUserLabel();
});

watchEffect(() => {
  router.currentRoute.value.fullPath;
  authVersion.value += 1;
});

function logout() {
  clearAuth();
  authVersion.value += 1;
  router.push('/login');
}
</script>
