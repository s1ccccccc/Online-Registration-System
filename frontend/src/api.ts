export interface AuthResponse {
  userId: number;
  phone: string | null;
  email: string | null;
  token: string;
}

export interface Department {
  id: number;
  name: string;
  description: string;
}

export interface Doctor {
  id: number;
  departmentId: number;
  name: string;
  title: string;
  specialty: string;
  profile: string;
}

export interface ScheduleSlot {
  id: number;
  doctorId: number;
  workDate: string;
  period: 'AM' | 'PM';
  periodLabel: string;
  totalQuota: number;
  availableQuota: number;
  status: 'AVAILABLE' | 'FULL' | 'SUSPENDED';
  statusLabel: string;
}

export interface Patient {
  id: number;
  name: string;
  idCardNo: string;
  phone: string;
}

export interface Appointment {
  id: number;
  appointmentNo: string;
  patientId: number;
  patientName: string;
  departmentId: number;
  departmentName: string;
  doctorId: number;
  doctorName: string;
  doctorTitle: string;
  scheduleSlotId: number;
  visitDate: string;
  period: 'AM' | 'PM';
  periodLabel: string;
  status: 'PENDING' | 'CANCELLED' | 'COMPLETED';
  statusLabel: string;
  createdAt: string;
  cancelledAt: string | null;
  cancellable: boolean;
}

interface ApiErrorBody {
  message?: string;
}

const API_BASE = import.meta.env.VITE_API_BASE ?? 'http://localhost:8080/api';
const TOKEN_KEY = 'ors_token';
const USER_KEY = 'ors_user';

let token = localStorage.getItem(TOKEN_KEY) ?? '';

export function setAuth(auth: AuthResponse) {
  token = auth.token;
  localStorage.setItem(TOKEN_KEY, auth.token);
  localStorage.setItem(USER_KEY, JSON.stringify({ userId: auth.userId, phone: auth.phone, email: auth.email }));
}

export function clearAuth() {
  token = '';
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
}

export function isLoggedIn() {
  return Boolean(token);
}

export function getCurrentUserLabel() {
  const raw = localStorage.getItem(USER_KEY);
  if (!raw) return '';
  try {
    const user = JSON.parse(raw) as { phone?: string | null; email?: string | null };
    return user.phone || user.email || '';
  } catch {
    return '';
  }
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...(options.headers as Record<string, string> | undefined)
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, { ...options, headers });
  if (!response.ok) {
    let message = `请求失败：${response.status}`;
    try {
      const body = (await response.json()) as ApiErrorBody;
      message = body.message || message;
    } catch {
      // Ignore non-JSON error response.
    }
    throw new Error(message);
  }
  return response.json() as Promise<T>;
}

export const api = {
  register: (body: { phone?: string; email?: string; password: string }) =>
    request<AuthResponse>('/auth/register', { method: 'POST', body: JSON.stringify(body) }),
  login: (body: { account: string; password: string }) =>
    request<AuthResponse>('/auth/login', { method: 'POST', body: JSON.stringify(body) }),
  departments: () => request<Department[]>('/departments'),
  doctors: (departmentId: number) => request<Doctor[]>(`/departments/${departmentId}/doctors`),
  schedules: (doctorId: number) => request<ScheduleSlot[]>(`/doctors/${doctorId}/schedules`),
  patients: () => request<Patient[]>('/patients'),
  createPatient: (body: { name: string; idCardNo: string; phone: string }) =>
    request<Patient>('/patients', { method: 'POST', body: JSON.stringify(body) }),
  appointments: () => request<Appointment[]>('/appointments'),
  appointment: (id: number) => request<Appointment>(`/appointments/${id}`),
  createAppointment: (body: { patientId: number; scheduleSlotId: number }) =>
    request<Appointment>('/appointments', { method: 'POST', body: JSON.stringify(body) }),
  cancelAppointment: (id: number) => request<Appointment>(`/appointments/${id}/cancel`, { method: 'POST' })
};
