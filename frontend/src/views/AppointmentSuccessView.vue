<template>
  <section class="page-section success-page">
    <div class="card success-panel">
      <p class="eyebrow">预约成功</p>
      <h1>请保存预约号</h1>

      <div v-if="loading" class="empty-state">正在加载预约详情...</div>
      <template v-else-if="appointment">
        <div class="appointment-number">{{ appointment.appointmentNo }}</div>
        <dl class="detail-list">
          <div>
            <dt>科室</dt>
            <dd>{{ appointment.departmentName }}</dd>
          </div>
          <div>
            <dt>医生</dt>
            <dd>{{ appointment.doctorName }}（{{ appointment.doctorTitle }}）</dd>
          </div>
          <div>
            <dt>就诊人</dt>
            <dd>{{ appointment.patientName }}</dd>
          </div>
          <div>
            <dt>就诊时间</dt>
            <dd>{{ appointment.visitDate }} {{ appointment.periodLabel }}</dd>
          </div>
        </dl>
        <div class="notice-box">
          <strong>注意事项</strong>
          <p>请携带就诊人有效身份证件，按预约时段提前到院取号。预约创建后 30 分钟内可在“我的预约”中取消。</p>
        </div>
        <div class="action-row">
          <RouterLink class="primary-link" to="/appointments">查看我的预约</RouterLink>
          <RouterLink class="secondary-button" to="/departments">继续挂号</RouterLink>
        </div>
      </template>
      <p v-else class="message error">{{ error || '预约详情不存在' }}</p>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { RouterLink, useRoute } from 'vue-router';
import { api, type Appointment } from '../api';
import { showError } from '../utils';

const route = useRoute();
const appointment = ref<Appointment | null>(null);
const loading = ref(false);
const error = ref('');

onMounted(async () => {
  try {
    loading.value = true;
    appointment.value = await api.appointment(Number(route.params.id));
  } catch (err) {
    error.value = showError(err);
  } finally {
    loading.value = false;
  }
});
</script>
