import { createRouter, createWebHistory } from 'vue-router';
import { isLoggedIn } from './api';
import LoginView from './views/LoginView.vue';
import DepartmentsView from './views/DepartmentsView.vue';
import DoctorsView from './views/DoctorsView.vue';
import SchedulesView from './views/SchedulesView.vue';
import PatientsView from './views/PatientsView.vue';
import AppointmentsView from './views/AppointmentsView.vue';
import AppointmentSuccessView from './views/AppointmentSuccessView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/departments' },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/departments', name: 'departments', component: DepartmentsView },
    { path: '/departments/:departmentId/doctors', name: 'doctors', component: DoctorsView },
    { path: '/doctors/:doctorId/schedules', name: 'schedules', component: SchedulesView },
    { path: '/patients', name: 'patients', component: PatientsView, meta: { requiresAuth: true } },
    { path: '/appointments', name: 'appointments', component: AppointmentsView, meta: { requiresAuth: true } },
    { path: '/appointment-success/:id', name: 'appointment-success', component: AppointmentSuccessView, meta: { requiresAuth: true } }
  ]
});

router.beforeEach((to) => {
  if (to.meta.requiresAuth && !isLoggedIn()) {
    return { name: 'login', query: { redirect: to.fullPath } };
  }
  if (to.name === 'login' && isLoggedIn()) {
    return { name: 'departments' };
  }
  return true;
});

export default router;
