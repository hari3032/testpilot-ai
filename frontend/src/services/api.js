// Talks to the Spring Boot backend. Every call returns { ok, data, error }.
// If the backend is not running, `ok` is false and the UI shows demo data
// with a banner explaining how to start the server.

const BASE = (import.meta.env.VITE_API_BASE || '') + '/api';

async function request(path, options = {}) {
  try {
    const res = await fetch(`${BASE}${path}`, {
      headers: { 'Content-Type': 'application/json' },
      ...options,
    });
    const body = await res.json().catch(() => null);
    if (!res.ok) {
      const err = { status: res.status, isNetwork: false };
      if (res.status === 404 || res.status === 405) err.isNetwork = true;
      return {
        ok: false,
        data: null,
        error: err.isNetwork ? 'Backend offline' : body?.message || `Request failed (${res.status})`,
      };
    }
    return { ok: true, data: body, error: null };
  } catch {
    return { ok: false, data: null, error: 'Backend offline' };
  }
}

export const api = {
  health: () => request('/health'),

  login: (email, password) =>
    request('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),

  register: (name, email, password, role) =>
    request('/auth/register', { method: 'POST', body: JSON.stringify({ name, email, password, role }) }),

  forgotPassword: (email) =>
    request('/auth/forgot-password', { method: 'POST', body: JSON.stringify({ email }) }),

  resetPassword: (email, otp, newPassword) =>
    request('/auth/reset-password', { method: 'POST', body: JSON.stringify({ email, otp, newPassword }) }),

  // OTP verification after signup
  verifyOtp: (email, otp) =>
    request('/auth/verify-otp', { method: 'POST', body: JSON.stringify({ email, otp }) }),

  resendOtp: (email) =>
    request('/auth/resend-otp', { method: 'POST', body: JSON.stringify({ email }) }),

  dashboard: () => request('/dashboard'),
  testCases: () => request('/test-cases'),
  createTestCase: (payload) =>
    request('/test-cases', { method: 'POST', body: JSON.stringify(payload) }),
  updateTestCase: (id, payload) =>
    request(`/test-cases/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteTestCase: (id) => request(`/test-cases/${id}`, { method: 'DELETE' }),

  bugs: () => request('/bugs'),
  createBug: (payload) =>
    request('/bugs', { method: 'POST', body: JSON.stringify(payload) }),
  updateBug: (id, payload) =>
    request(`/bugs/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteBug: (id) => request(`/bugs/${id}`, { method: 'DELETE' }),

  apiTests: () => request('/api-tests'),
  createApiTest: (payload) =>
    request('/api-tests', { method: 'POST', body: JSON.stringify(payload) }),
  updateApiTest: (id, payload) =>
    request(`/api-tests/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteApiTest: (id) => request(`/api-tests/${id}`, { method: 'DELETE' }),
  runApiTest: (id) => request(`/api-tests/${id}/run`, { method: 'POST' }),

  automationTests: () => request('/automation-tests'),
  createAutomationTest: (payload) =>
    request('/automation-tests', { method: 'POST', body: JSON.stringify(payload) }),
  updateAutomationTest: (id, payload) =>
    request(`/automation-tests/${id}`, { method: 'PUT', body: JSON.stringify(payload) }),
  deleteAutomationTest: (id) => request(`/automation-tests/${id}`, { method: 'DELETE' }),
  runAutomationTest: (id) => request(`/automation-tests/${id}/run`, { method: 'POST' }),

  // AI endpoints (Spring AI + OpenAI on the server)
  aiGenerateTestCases: (feature) =>
    request('/ai/test-cases', { method: 'POST', body: JSON.stringify({ feature }) }),
  aiBugReport: (description) =>
    request('/ai/bug-report', { method: 'POST', body: JSON.stringify({ description }) }),
  aiChat: (message) =>
    request('/ai/chat', { method: 'POST', body: JSON.stringify({ message }) }),
  aiStatus: () => request('/ai/status'),

  reports: () => request('/reports'),
  users: () => request('/users'),
  updateUserRole: (id, role) =>
    request(`/users/${id}/role`, { method: 'PUT', body: JSON.stringify({ role }) }),
  deleteUser: (id) => request(`/users/${id}`, { method: 'DELETE' }),
};
