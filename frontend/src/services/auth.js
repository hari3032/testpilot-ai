// Authentication helpers: online login/register against the Spring Boot
// backend, with an offline demo-mode fallback when the backend is unreachable.
// Demo mode is always labelled in the UI; it never pretends to be the backend.
import { api, saveSession, clearSession } from './api.js';
import { demoAccounts } from './seedData.js';

export const ROLES = ['ADMIN', 'QA_LEAD', 'TESTER', 'DEVELOPER'];

export const ROLE_LABELS = {
  ADMIN: 'Admin',
  QA_LEAD: 'QA Lead',
  TESTER: 'Tester',
  DEVELOPER: 'Developer'
};

export function roleLabel(role) {
  return ROLE_LABELS[role] || role || 'User';
}

// Role-based UI rule: only Admin / QA Lead see Delete buttons.
// (The backend enforces the same rule on the API - see footer note in the UI.)
export function canDelete(user) {
  return !!user && (user.role === 'ADMIN' || user.role === 'QA_LEAD');
}

export async function loginUser(email, password) {
  const cleanEmail = (email || '').trim().toLowerCase();
  try {
    const res = await api.login(cleanEmail, password);
    saveSession(res.token, res.user, false);
    return { user: res.user, demoMode: false };
  } catch (err) {
    if (!err.isNetwork) throw err; // backend answered (e.g. 401) - show its message
    // Backend unreachable -> offline demo mode for the known demo accounts.
    const account = demoAccounts.find(
      (a) => a.email === cleanEmail && a.password === password
    );
    if (!account) {
      throw new Error(
        'Backend is unreachable (offline demo mode). Use one of the demo accounts below, ' +
        'or start the Spring Boot backend and try again.'
      );
    }
    const user = { id: account.id, name: account.name, email: account.email, role: account.role };
    saveSession('demo-token-' + account.role.toLowerCase(), user, true);
    return { user, demoMode: true };
  }
}

export async function registerUser(name, email, password, role) {
  const cleanEmail = (email || '').trim().toLowerCase();
  try {
    const res = await api.register({ name: name.trim(), email: cleanEmail, password, role });
    saveSession(res.token, res.user, false);
    return { user: res.user, demoMode: false };
  } catch (err) {
    if (!err.isNetwork) throw err;
    // Offline: create a local demo user so the UI can still be explored.
    const user = { id: Date.now(), name: name.trim(), email: cleanEmail, role };
    saveSession('demo-token-' + role.toLowerCase(), user, true);
    return { user, demoMode: true };
  }
}

export function logoutUser() {
  clearSession();
}
