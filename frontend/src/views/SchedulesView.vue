<template>
  <section class="page-section">
    <div class="page-header">
      <div>
        <h1>选择号源并预约</h1>
      </div>
      <RouterLink class="secondary-button" to="/departments">重新选择科室</RouterLink>
    </div>

    <p v-if="message" class="message" :class="messageType">{{ message }}</p>

    <div class="two-column-layout">
      <section class="card">
        <h2 class="card-title">医生排班</h2>
        <div v-if="loading" class="empty-state">正在加载号源...</div>
        <div v-else-if="schedules.length" class="schedule-list">
          <button
            v-for="slot in schedules"
            :key="slot.id"
            class="slot-card"
            :class="{ selected: selectedSlotId === slot.id, disabled: slot.status !== 'AVAILABLE' }"
            type="button"
            :disabled="slot.status !== 'AVAILABLE'"
            @click="selectedSlotId = slot.id"
          >
            <strong>{{ formatDate(slot.workDate) }}</strong>
            <span>{{ slot.periodLabel }}</span>
            <small>{{ slot.statusLabel }}，剩余 {{ slot.availableQuota }}/{{ slot.totalQuota }}</small>
          </button>
        </div>
        <div v-else class="empty-state">暂无可展示号源。</div>
      </section>

      <aside class="card booking-card">
        <h2 class="card-title">提交预约</h2>
        <template v-if="loggedIn">
          <label class="field-label">
            选择就诊人
            <select v-model="selectedPatientId">
              <option value="">请选择就诊人</option>
              <option v-for="patient in patients" :key="patient.id" :value="patient.id">
                {{ patient.name }} - {{ patient.phone }}
              </option>
            </select>
          </label>
          <RouterLink class="inline-link" to="/patients">管理就诊人</RouterLink>
          <button class="primary-button full" type="button" :disabled="!canSubmit || submitting" @click="submitAppointment">
            提交预约
          </button>
        </template>
        <template v-else>
          <p class="muted-text">登录后才能提交预约。</p>
          <RouterLink class="primary-link block" :to="`/login?redirect=${encodeURIComponent(route.fullPath)}`">去登录</RouterLink>
        </template>
      </aside>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { RouterLink, useRoute, useRouter } from 'vue-router';
import { api, isLoggedIn, type Patient, type ScheduleSlot } from '../api';
import { formatDate, showError } from '../utils';

const route = useRoute();
const router = useRouter();
const schedules = ref<ScheduleSlot[]>([]);
const patients = ref<Patient[]>([]);
const selectedSlotId = ref<number | null>(null);
const selectedPatientId = ref<number | ''>('');
const loading = ref(false);
const submitting = ref(false);
const message = ref('');
const messageType = ref<'success' | 'error'>('success');
const loggedIn = computed(() => isLoggedIn());
const canSubmit = computed(() => Boolean(selectedSlotId.value && selectedPatientId.value));

onMounted(async () => {
  await loadSchedules();
  if (isLoggedIn()) {
    await loadPatients();
  }
});

async function loadSchedules() {
  try {
    loading.value = true;
    schedules.value = await api.schedules(Number(route.params.doctorId));
  } catch (err) {
    showMessage(showError(err), 'error');
  } finally {
    loading.value = false;
  }
}

async function loadPatients() {
  try {
    patients.value = await api.patients();
    selectedPatientId.value = patients.value[0]?.id ?? '';
  } catch (err) {
    showMessage(showError(err), 'error');
  }
}

async function submitAppointment() {
  if (!selectedSlotId.value || !selectedPatientId.value) return;
  try {
    submitting.value = true;
    const appointment = await api.createAppointment({
      patientId: Number(selectedPatientId.value),
      scheduleSlotId: selectedSlotId.value
    });
    router.push(`/appointment-success/${appointment.id}`);
  } catch (err) {
    showMessage(showError(err), 'error');
    await loadSchedules();
  } finally {
    submitting.value = false;
  }
}

function showMessage(text: string, type: 'success' | 'error') {
  message.value = text;
  messageType.value = type;
}
</script>
