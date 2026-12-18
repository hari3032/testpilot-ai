// REST client for the Spring Boot backend (/api/**).
// In dev, Vite proxies /api to http://localhost:8080 (see vite.config.js).
// The JWT from login/register is stored in localStorage and sent as
// "Authorization: Bearer <token>" on every request.
// When the backend is unreachable, requests throw an error with
// isNetwork = true so the UI can fall back to offline demo mode.

const BASE = (import.meta.env.VITE_API_BASE || '') + '/api';
const TOKEN_KEY = 'testpilot_token';
const USER_KEY = 'testpilot_user';
const DEMO_KEY = 'testpilot_demo_mode';

export function saveSession(token, user, demoMode = false) {
  localStorage.setItem(TOKEN_KEY, token);
  localStorage.setItem(USER_KEY, JSON.stringify(user));
  localStorage.setItem(DEMO_KEY, demoMode ? '1' : '0');
}

export function loadSession() {
  try {
    const token = localStorage.getItem(TOKEN_KEY);
    const user = JSON.parse(localStorage.getItem(USER_KEY));
    const demoMode = localStorage.getItem(DEMO_KEY) === '1';
    return token && user ? { token, user, demoMode } : null;
  } catch {
    return null;
  }
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  localStorage.removeItem(DEMO_KEY);
}

async function request(path, options = {}) {
  const token = localStorage.getItem(TOKEN_KEY);
  let response;
  try {
    response = await fetch(`${BASE}${path}`, {
      headers: {
        'Content-Type': 'application/json',
        ...(token && token !== 'demo-token' ? { Authorization: `Bearer ${token}` } : {}),
      },
      ...options,
    });
  } catch {
    const err = new Error(
      'Cannot reach the backend. Is the Spring Boot server running on port 8080?'
    );
    err.isNetwork = true;
    throw err;
  }
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    const err = new Error(data?.message || `Request failed with status ${response.status}`);
    err.status = response.status;
    if (response.status === 404 || response.status === 405) err.isNetwork = true;
    throw err;
  }
  return data;
}

const post = (path, body) => request(path, { method: 'POST', body: JSON.stringify(body) });
const put = (path, body) => request(path, { method: 'PUT', body: JSON.stringify(body) });
const patch = (path, body) => request(path, { method: 'PATCH', body: JSON.stringify(body) });
const del = (path) => request(path, { method: 'DELETE' });

// Spring Data Page<T> responses are { content: [...], totalElements, ... }.
// These helpers normalize both plain arrays and paged responses.
export function unwrapPage(data) {
  if (Array.isArray(data)) return { content: data, totalElements: data.length, totalPages: 1 };
  return data ?? { content: [], totalElements: 0, totalPages: 0 };
}

function pageQuery({ page = 0, size = 20, search = '', sortBy, sortDir } = {}) {
  const params = new URLSearchParams();
  params.set('page', page);
  params.set('size', size);
  if (search) params.set('search', search);
  if (sortBy) params.set('sortBy', sortBy);
  if (sortDir) params.set('sortDir', sortDir);
  return `?${params.toString()}`;
}

export const api = {
  health: () => request('/health'),

  // Auth
  login: (email, password) => post('/auth/login', { email, password }),
  register: (payload) => post('/auth/register', payload),
  forgotPassword: (email) => post('/auth/forgot-password', { email }),
  verifyOtp: (email, otp) => post('/auth/verify-otp', { email, otp }),
  resendOtp: (email) => post('/auth/resend-otp', { email }),
  resetPassword: (email, otp, newPassword) =>
    post('/auth/reset-password', { email, otp, newPassword }),

  // Dashboard
  dashboard: () => request('/dashboard'),

  // Projects
  projects: () => request('/projects'),
  createProject: (payload) => post('/projects', payload),
  updateProject: (id, payload) => put(`/projects/${id}`, payload),
  deleteProject: (id) => del(`/projects/${id}`),

  // Sprints
  sprints: () => request('/sprints'),
  createSprint: (payload) => post('/sprints', payload),
  updateSprint: (id, payload) => put(`/sprints/${id}`, payload),
  deleteSprint: (id) => del(`/sprints/${id}`),

  // User stories
  stories: () => request('/stories'),
  createStory: (payload) => post('/stories', payload),
  updateStory: (id, payload) => put(`/stories/${id}`, payload),
  deleteStory: (id) => del(`/stories/${id}`),

  // Test cases (paged: { content, totalElements, totalPages })
  testCases: (query) => request(`/test-cases${pageQuery(query)}`),
  createTestCase: (payload) => post('/test-cases', payload),
  updateTestCase: (id, payload) => put(`/test-cases/${id}`, payload),
  deleteTestCase: (id) => del(`/test-cases/${id}`),

  // Bugs (paged)
  bugs: (query) => request(`/bugs${pageQuery(query)}`),
  createBug: (payload) => post('/bugs', payload),
  updateBug: (id, payload) => put(`/bugs/${id}`, payload),
  deleteBug: (id) => del(`/bugs/${id}`),

  // API tests
  apiTests: () => request('/api-tests'),
  createApiTest: (payload) => post('/api-tests', payload),
  updateApiTest: (id, payload) => put(`/api-tests/${id}`, payload),
  deleteApiTest: (id) => del(`/api-tests/${id}`),
  runApiTest: (id) => post(`/api-tests/${id}/run`, {}),

  // Automation tests
  automationTests: () => request('/automation-tests'),
  createAutomationTest: (payload) => post('/automation-tests', payload),
  updateAutomationTest: (id, payload) => put(`/automation-tests/${id}`, payload),
  deleteAutomationTest: (id) => del(`/automation-tests/${id}`),
  runAutomationTest: (id) => post(`/automation-tests/${id}/run`, {}),

  // AI (Spring AI + OpenAI on the server)
  aiStatus: () => request('/ai/status'),
  aiGenerateTestCases: (feature) => post('/ai/test-cases', { feature }),
  aiBugReport: (description) => post('/ai/bug-report', { description }),
  aiChat: (message) => post('/ai/chat', { message }),

  // Activity / audit (paged)
  audit: (query) => request(`/audit${pageQuery(query)}`),

  // Reports & users
  reports: () => request('/reports'),
  users: () => request('/users'),
  updateUserRole: (id, role) => patch(`/users/${id}/role`, { role }),
  deleteUser: (id) => del(`/users/${id}`),
};
