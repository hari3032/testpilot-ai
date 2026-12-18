// REST API client for the Spring Boot backend.
// - Sends "Authorization: Bearer <token>" when a session token is stored.
// - Network failures (backend unreachable) throw an error with isNetwork=true
//   so callers can switch to the clearly-labelled offline demo mode.
// - HTTP failures throw an error with .status set (401/403/400/...).
const BASE = '/api';

export const TOKEN_KEY = 'testpilot.token';
export const USER_KEY = 'testpilot.user';
export const DEMO_KEY = 'testpilot.demoMode';

export function getToken() {
  try { return localStorage.getItem(TOKEN_KEY); } catch (e) { return null; }
}

export function saveSession(token, user, demoMode) {
  try {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USER_KEY, JSON.stringify(user));
    localStorage.setItem(DEMO_KEY, demoMode ? 'true' : 'false');
  } catch (e) { /* storage unavailable - session lasts for this page only */ }
}

export function clearSession() {
  try {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    localStorage.removeItem(DEMO_KEY);
  } catch (e) { /* ignore */ }
}

export function storedSession() {
  try {
    const token = localStorage.getItem(TOKEN_KEY);
    const userRaw = localStorage.getItem(USER_KEY);
    if (!token || !userRaw) return null;
    return {
      token,
      user: JSON.parse(userRaw),
      demoMode: localStorage.getItem(DEMO_KEY) === 'true' || token.startsWith('demo-')
    };
  } catch (e) {
    return null;
  }
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...(options.headers || {}) };
  const token = getToken();
  if (token) headers.Authorization = 'Bearer ' + token;

  let response;
  try {
    response = await fetch(BASE + path, { ...options, headers });
  } catch (e) {
    const err = new Error('Backend unreachable');
    err.isNetwork = true;
    throw err;
  }

  if (!response.ok) {
    let message = 'Request failed with status ' + response.status;
    try {
      const body = await response.json();
      if (body.message) message = body.message;
      else if (body.error) message = body.error;
    } catch (e) { /* keep default message */ }
    const err = new Error(message);
    err.status = response.status;
    throw err;
  }

  if (response.status === 204) return null;
  const text = await response.text();
  if (!text) return null;
  try { return JSON.parse(text); } catch (e) { return text; }
}

function queryString(params) {
  const p = new URLSearchParams();
  Object.entries(params || {}).forEach(([key, value]) => {
    if (value !== undefined && value !== null && value !== '' && value !== 'All') {
      p.set(key, value);
    }
  });
  const s = p.toString();
  return s ? '?' + s : '';
}

// List endpoints return { content, page, size, totalElements, totalPages }.
// Handle a plain array too, defensively.
export function unwrapPage(data) {
  if (Array.isArray(data)) {
    return { content: data, page: 0, size: data.length, totalElements: data.length, totalPages: 1 };
  }
  if (data && Array.isArray(data.content)) {
    return {
      content: data.content,
      page: data.page ?? 0,
      size: data.size ?? data.content.length,
      totalElements: data.totalElements ?? data.content.length,
      totalPages: data.totalPages ?? 1
    };
  }
  return { content: [], page: 0, size: 0, totalElements: 0, totalPages: 1 };
}

const post = (path, data) => request(path, { method: 'POST', body: JSON.stringify(data) });

export const api = {
  // Auth
  register: (data) => post('/auth/register', data),
  login: (email, password) => post('/auth/login', { email, password }),
  me: () => request('/auth/me'),

  // Paged lists: params may include page, size, sortBy, direction, search + filters
  list: (resource, params) => request('/' + resource + queryString(params)).then(unwrapPage),
  getProjects: (params) => api.list('projects', params),
  getTestCases: (params) => api.list('test-cases', params),
  getDefects: (params) => api.list('defects', params),
  getStories: (params) => api.list('stories', params),
  getSprints: (params) => api.list('sprints', params),
  getDashboard: () => request('/dashboard'),

  create: (resource, data) => post('/' + resource, data),
  update: (resource, id, data) => request('/' + resource + '/' + id, { method: 'PUT', body: JSON.stringify(data) }),
  remove: (resource, id) => request('/' + resource + '/' + id, { method: 'DELETE' }),
  moveStory: (id, status) => request('/stories/' + id + '/move', { method: 'PATCH', body: JSON.stringify({ status }) }),

  // Global search across projects / test cases / defects / stories
  search: (q) => request('/search' + queryString({ q })),

  // Reports
  reportSummary: () => request('/reports/summary'),
  reportModulePassRate: () => request('/reports/module-pass-rate'),
  reportDefectAgeing: () => request('/reports/defect-ageing'),
  reportExecutionTrend: () => request('/reports/execution-trend'),
  reportSeverityDistribution: () => request('/reports/severity-distribution'),

  // AI (responses include mode: "spring-ai" or "built-in-fallback")
  chat: (message) => post('/ai/chat', { message }),
  aiGenerateTestCases: (requirement) => post('/ai/generate-test-cases', { requirement }),
  aiDuplicateCheck: (title, description) => post('/ai/duplicate-check', { title, description }),
  aiSeverity: (title, description) => post('/ai/severity', { title, description }),
  aiRiskyModules: () => request('/ai/risky-modules'),
  aiSprintRisk: (sprintId) => request('/ai/sprint-risk' + queryString({ sprintId })),

  // Activity / audit trail
  activity: (limit) => request('/activity' + queryString({ limit: limit || 20 })),
  audit: (entityType, entityId) => request('/audit' + queryString({ entityType, entityId }))
};
