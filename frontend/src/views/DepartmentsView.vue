<template>
  <section class="page-section">
    <div class="page-header">
      <div>
        <h1>选择科室</h1>
      </div>
    </div>

    <p v-if="error" class="message error">{{ error }}</p>
    <div v-if="loading" class="empty-state">正在加载科室...</div>

    <div v-else class="grid-list department-list">
      <RouterLink v-for="department in departments" :key="department.id" class="card item-card" :to="`/departments/${department.id}/doctors`">
        <h2>{{ department.name }}</h2>
        <p>{{ department.description }}</p>
        <span>查看医生</span>
      </RouterLink>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { api, type Department } from '../api';
import { showError } from '../utils';

const departments = ref<Department[]>([]);
const loading = ref(false);
const error = ref('');

onMounted(async () => {
  try {
    loading.value = true;
    departments.value = await api.departments();
  } catch (err) {
    error.value = showError(err);
  } finally {
    loading.value = false;
  }
});
</script>
