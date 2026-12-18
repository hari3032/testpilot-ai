import React, { useState } from 'react';
import { demoAccounts } from '../services/seedData.js';
import { ROLES, roleLabel } from '../services/auth.js';

// Login + Register screens. Quick demo-login buttons use the seeded demo
// accounts; if the backend is unreachable they log in locally in the clearly
// labelled offline demo mode (handled in services/auth.js).
export default function AuthPage({ onLogin, onRegister }) {
  const [mode, setMode] = useState('login'); // 'login' | 'register'
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('TESTER');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const run = async (fn) => {
    setBusy(true);
    setError('');
    try {
      await fn();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const submitLogin = (e) => {
    e.preventDefault();
    run(() => onLogin(email, password));
  };

  const submitRegister = (e) => {
    e.preventDefault();
    run(() => onRegister(name, email, password, role));
  };

  const demoLogin = (account) => {
    setEmail(account.email);
    setPassword(account.password);
    run(() => onLogin(account.email, account.password));
  };

  return (
    <div className="auth-wrap">
      <div className="auth-card" data-testid="auth-page">
        <div className="logo dark" data-testid="app-logo">✈️ TestPilot <span>AI</span></div>
        <p className="tagline dark">Test Management &amp; Bug Tracking</p>

        <div className="auth-tabs">
          <button type="button" data-testid="auth-tab-login"
                  className={'auth-tab' + (mode === 'login' ? ' active' : '')}
                  onClick={() => { setMode('login'); setError(''); }}>
            Login
          </button>
          <button type="button" data-testid="auth-tab-register"
                  className={'auth-tab' + (mode === 'register' ? ' active' : '')}
                  onClick={() => { setMode('register'); setError(''); }}>
            Register
          </button>
        </div>

        {error && <p className="error" data-testid="auth-error">{error}</p>}

        {mode === 'login' ? (
          <form data-testid="login-form" onSubmit={submitLogin}>
            <label className="field">
              <span>Email *</span>
              <input data-testid="login-email" type="email" required autoComplete="email"
                     placeholder="you@example.com" value={email}
                     onChange={(e) => setEmail(e.target.value)} />
            </label>
            <label className="field">
              <span>Password *</span>
              <input data-testid="login-password" type="password" required autoComplete="current-password"
                     placeholder="Your password" value={password}
                     onChange={(e) => setPassword(e.target.value)} />
            </label>
            <button type="submit" className="btn primary auth-submit" data-testid="login-submit-btn" disabled={busy}>
              {busy ? 'Logging in...' : 'Login'}
            </button>
          </form>
        ) : (
          <form data-testid="register-form" onSubmit={submitRegister}>
            <label className="field">
              <span>Full name *</span>
              <input data-testid="register-name" required autoComplete="name"
                     placeholder="Your name" value={name}
                     onChange={(e) => setName(e.target.value)} />
            </label>
            <label className="field">
              <span>Email *</span>
              <input data-testid="register-email" type="email" required autoComplete="email"
                     placeholder="you@example.com" value={email}
                     onChange={(e) => setEmail(e.target.value)} />
            </label>
            <label className="field">
              <span>Password *</span>
              <input data-testid="register-password" type="password" required autoComplete="new-password"
                     placeholder="Choose a password" value={password}
                     onChange={(e) => setPassword(e.target.value)} />
            </label>
            <label className="field">
              <span>Role</span>
              <select data-testid="register-role" value={role} onChange={(e) => setRole(e.target.value)}>
                {ROLES.map((r) => <option key={r} value={r}>{roleLabel(r)}</option>)}
              </select>
            </label>
            <button type="submit" className="btn primary auth-submit" data-testid="register-submit-btn" disabled={busy}>
              {busy ? 'Creating account...' : 'Register'}
            </button>
          </form>
        )}

        <div className="demo-login">
          <h3>Quick demo login</h3>
          <p className="hint">
            Seeded demo accounts. If the backend is offline, these log in locally in
            <b> Demo mode</b> with seed data.
          </p>
          <div className="demo-login-grid">
            {demoAccounts.map((a) => (
              <button key={a.role} type="button" className="btn secondary demo-btn"
                      data-testid={'demo-login-' + a.role.toLowerCase()}
                      disabled={busy} onClick={() => demoLogin(a)}>
                {roleLabel(a.role)}
                <span>{a.email}</span>
              </button>
            ))}
          </div>
        </div>

        <p className="hint auth-foot">
          Built by Hari Gowri Gari • Java • Spring Boot • React • Selenium.
          Role permissions are enforced in this UI and also by the backend API.
        </p>
      </div>
    </div>
  );
}
