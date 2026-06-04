<template>
  <section class="page-section">
    <div class="page-header">
      <div>
        <h1>我的预约</h1>
      </div>
      <RouterLink class="secondary-button" to="/departments">继续挂号</RouterLink>
    </div>

    <p v-if="message" class="message" :class="messageType">{{ message }}</p>
    <div v-if="loading" class="empty-state">正在加载预约记录...</div>

    <div v-else-if="appointments.length" class="record-list">
      <article v-for="appointment in appointments" :key="appointment.id" class="card record-card">
        <div>
          <div class="record-title">
            <h2>{{ appointment.departmentName }} · {{ appointment.doctorName }}</h2>
            <span class="status-pill" :class="appointment.status.toLowerCase()">{{ appointment.statusLabel }}</span>
          </div>
          <p>就诊人：{{ appointment.patientName }}</p>
          <p>就诊时间：{{ appointment.visitDate }} {{ appointment.periodLabel }}</p>
          <p>预约号：{{ appointment.appointmentNo }}</p>
        </div>
        <button v-if="appointment.cancellable" class="danger-button" type="button" :disabled="cancellingId === appointment.id" @click="cancelAppointment(appointment.id)">
          取消预约
        </button>
      </article>
    </div>
    <div v-else class="empty-state">暂无预约记录。</div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink } from 'vue-router';
import { api, type Appointment } from '../api';
import { showError } from '../utils';

const appointments = ref<Appointment[]>([]);
const loading = ref(false);
const cancellingId = ref<number | null>(null);
const message = ref('');
const messageType = ref<'success' | 'error'>('success');

onMounted(loadAppointments);

async function loadAppointments() {
  try {
    loading.value = true;
    appointments.value = await api.appointments();
  } catch (err) {
    showMessage(showError(err), 'error');
  } finally {
    loading.value = false;
  }
}

async function cancelAppointment(id: number) {
  try {
    cancellingId.value = id;
    await api.cancelAppointment(id);
    await loadAppointments();
    showMessage('预约已取消，号源已释放', 'success');
  } catch (err) {
    showMessage(showError(err), 'error');
  } finally {
    cancellingId.value = null;
  }
}

function showMessage(text: string, type: 'success' | 'error') {
  message.value = text;
  messageType.value = type;
}
</script>
