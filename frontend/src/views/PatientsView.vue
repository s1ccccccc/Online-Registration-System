<template>
  <section class="page-section">
    <div class="page-header">
      <div>
        <h1 class="patient-page-title">就诊人管理</h1>
      </div>
    </div>

    <p v-if="message" class="message" :class="messageType">{{ message }}</p>

    <div class="two-column-layout">
      <section class="card">
        <h2 class="card-title">就诊人列表</h2>
        <div v-if="loading" class="empty-state">正在加载就诊人...</div>
        <div v-else-if="patients.length" class="patient-list">
          <article v-for="patient in patients" :key="patient.id" class="patient-card">
            <strong>{{ patient.name }}</strong>
            <span>{{ maskIdCard(patient.idCardNo) }}</span>
            <span>{{ patient.phone }}</span>
          </article>
        </div>
        <div v-else class="empty-state">暂无就诊人，请先添加。</div>
      </section>

      <section class="card">
        <h2 class="card-title">添加就诊人</h2>
        <form class="form-stack" @submit.prevent="addPatient">
          <label>
            姓名
            <input v-model.trim="form.name" required placeholder="请输入姓名" />
          </label>
          <label>
            身份证号
            <input v-model.trim="form.idCardNo" required maxlength="18" placeholder="请输入18位身份证号" />
          </label>
          <label>
            手机号
            <input v-model.trim="form.phone" required maxlength="11" placeholder="请输入手机号" />
          </label>
          <button class="primary-button" type="submit" :disabled="submitting">添加</button>
        </form>
      </section>
    </div>
  </section>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { api, type Patient } from '../api';
import { maskIdCard, showError } from '../utils';

const patients = ref<Patient[]>([]);
const loading = ref(false);
const submitting = ref(false);
const message = ref('');
const messageType = ref<'success' | 'error'>('success');
const form = reactive({ name: '', idCardNo: '', phone: '' });

onMounted(loadPatients);

async function loadPatients() {
  try {
    loading.value = true;
    patients.value = await api.patients();
  } catch (err) {
    showMessage(showError(err), 'error');
  } finally {
    loading.value = false;
  }
}

async function addPatient() {
  try {
    submitting.value = true;
    await api.createPatient(form);
    form.name = '';
    form.idCardNo = '';
    form.phone = '';
    await loadPatients();
    showMessage('就诊人已添加', 'success');
  } catch (err) {
    showMessage(showError(err), 'error');
  } finally {
    submitting.value = false;
  }
}

function showMessage(text: string, type: 'success' | 'error') {
  message.value = text;
  messageType.value = type;
}
</script>
