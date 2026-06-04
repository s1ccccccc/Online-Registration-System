<template>
  <section class="page-section">
    <div class="page-header">
      <div>
        <h1>选择医生</h1>
      </div>
      <RouterLink class="secondary-button" to="/departments">返回科室</RouterLink>
    </div>

    <p v-if="error" class="message error">{{ error }}</p>
    <div v-if="loading" class="empty-state">正在加载医生...</div>

    <div v-else-if="doctors.length" class="grid-list doctor-list">
      <RouterLink v-for="doctor in doctors" :key="doctor.id" class="card item-card doctor-card" :to="`/doctors/${doctor.id}/schedules`">
        <div class="doctor-title">
          <h2>{{ doctor.name }}</h2>
          <span>{{ doctor.title }}</span>
        </div>
        <p><strong>专长：</strong>{{ doctor.specialty }}</p>
        <p>{{ doctor.profile }}</p>
        <span>查看号源</span>
      </RouterLink>
    </div>
    <div v-else class="empty-state">该科室暂无医生。</div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { api, type Doctor } from '../api';
import { showError } from '../utils';

const route = useRoute();
const doctors = ref<Doctor[]>([]);
const loading = ref(false);
const error = ref('');

onMounted(async () => {
  try {
    loading.value = true;
    const departmentId = Number(route.params.departmentId);
    doctors.value = await api.doctors(departmentId);
  } catch (err) {
    error.value = showError(err);
  } finally {
    loading.value = false;
  }
});
</script>
