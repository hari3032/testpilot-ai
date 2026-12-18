import React, { useEffect, useRef, useState } from 'react';
import { api } from '../services/api.js';
import {
  generateTestCases, checkDuplicates, recommendSeverity, riskyModules, sprintRisk
} from '../services/aiFallback.js';

// AI Insights page. Online it calls the backend /api/ai/* endpoints and shows
// the returned mode honestly ("spring-ai" vs "built-in-fallback"). In demo
// mode the same features run locally via services/aiFallback.js.
export function modeLabel(mode) {
  if (mode === 'spring-ai') return 'Mode: spring-ai (Spring AI backend)';
  if (mode === 'built-in-fallback') return 'Mode: built-in-fallback (rule-based assistant)';
  if (mode === 'offline-demo') return 'Mode: built-in-fallback (offline demo, computed in browser)';
  return 'Mode: backend response';
}

const asList = (data, keys) => {
  if (Array.isArray(data)) return data;
  if (data && typeof data === 'object') {
    for (const k of keys) if (Array.isArray(data[k])) return data[k];
  }
  return [];
};

function normaliseGenerated(data) {
  return asList(data, ['testCases', 'cases', 'generatedTestCases', 'content']).map((item) => {
    if (typeof item === 'string') {
      return { title: item, module: 'General', type: 'Functional', priority: 'Medium', steps: '', expectedResult: '', status: 'Not Run' };
    }
    return {
      title: item.title || item.name || 'Untitled test case',
      module: item.module || 'General',
      type: item.type || 'Functional',
      priority: item.priority || 'Medium',
      steps: Array.isArray(item.steps) ? item.steps.join('\n') : (item.steps || ''),
      expectedResult: item.expectedResult || item.expected || '',
      status: item.status || 'Not Run'
    };
  });
}

function normaliseDuplicates(data) {
  return asList(data, ['duplicates', 'matches', 'similar', 'results']).map((d) => {
    const raw = d.similarityPercent ?? d.similarity ?? d.score ?? 0;
    const percent = raw > 1 ? Math.round(raw) : Math.round(raw * 100);
    return {
      id: d.id ?? d.defectId,
      title: d.title || d.defectTitle || 'Existing defect',
      module: d.module, severity: d.severity, status: d.status,
      similarityPercent: percent,
      verdict: d.verdict || (percent >= 50 ? 'Likely duplicate' : percent >= 30 ? 'Possibly related' : 'Low similarity')
    };
  });
}

function normaliseRisky(data) {
  return asList(data, ['modules', 'riskyModules', 'results']).map((m) => ({
    module: m.module || m.name || 'General',
    riskScore: m.riskScore ?? m.score ?? 0,
    level: m.level || m.riskLevel || 'Low',
    openDefects: m.openDefects ?? 0,
    failed: m.failed ?? m.failedCases ?? 0,
    passRate: m.passRate ?? null,
    reason: m.reason || ''
  }));
}

export default function AiInsights({ defects, testCases, stories, sprints, demoMode,
                                     onAddTestCases, onNavigate }) {
  const [requirement, setRequirement] = useState('User should be able to login with email and password');
  const [generated, setGenerated] = useState(null);
  const [genMode, setGenMode] = useState(null);
  const [added, setAdded] = useState(new Set());
  const [addMessage, setAddMessage] = useState('');

  const [dupTitle, setDupTitle] = useState('Checkout allowed with empty cart and no validation');
  const [dupDesc, setDupDesc] = useState('User can proceed to checkout even when cart is empty');
  const [dupResults, setDupResults] = useState(null);
  const [dupMode, setDupMode] = useState(null);

  const [sevTitle, setSevTitle] = useState('App crashes on placing order');
  const [sevDesc, setSevDesc] = useState('Clicking Place Order crashes the page for all users');
  const [sevResult, setSevResult] = useState(null);
  const [sevMode, setSevMode] = useState(null);

  const [risky, setRisky] = useState(null);
  const [riskyMode, setRiskyMode] = useState(null);

  const [sprintId, setSprintId] = useState('');
  const [risk, setRisk] = useState(null);
  const [riskMode, setRiskMode] = useState(null);

  const [busy, setBusy] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    if (!sprintId && sprints.length) {
      const active = sprints.find((s) => String(s.status).toLowerCase() === 'active');
      setSprintId(String((active || sprints[0]).id));
    }
  }, [sprints, sprintId]);

  // Run an AI feature: backend first when online, local fallback otherwise.
  const runAi = async (key, onlineFn, localFn, apply) => {
    setBusy(key);
    setError('');
    try {
      if (demoMode) {
        apply(localFn(), 'offline-demo');
        return;
      }
      const res = await onlineFn();
      apply(res, (res && res.mode) || 'backend');
    } catch (e) {
      // Backend AI endpoint failed - fall back locally and label it.
      apply(localFn(), 'built-in-fallback');
    } finally {
      setBusy('');
    }
  };

  const handleGenerate = () => runAi('generate',
    () => api.aiGenerateTestCases(requirement),
    () => ({ testCases: generateTestCases(requirement) }),
    (res, mode) => { setGenerated(normaliseGenerated(res)); setGenMode(mode); setAdded(new Set()); setAddMessage(''); });

  const handleDuplicates = () => runAi('duplicate',
    () => api.aiDuplicateCheck(dupTitle, dupDesc),
    () => ({ duplicates: checkDuplicates({ title: dupTitle, description: dupDesc }, defects) }),
    (res, mode) => { setDupResults(normaliseDuplicates(res)); setDupMode(mode); });

  const handleSeverity = () => runAi('severity',
    () => api.aiSeverity(sevTitle, sevDesc),
    () => recommendSeverity({ title: sevTitle, description: sevDesc }),
    (res, mode) => {
      setSevResult({
        severity: res.severity || res.recommendedSeverity || 'Major',
        priority: res.priority || res.recommendedPriority || 'Medium',
        reason: res.reason || res.rationale || ''
      });
      setSevMode(mode);
    });

  const handleRisky = () => runAi('risky',
    () => api.aiRiskyModules(),
    () => ({ modules: riskyModules(testCases, defects) }),
    (res, mode) => { setRisky(normaliseRisky(res)); setRiskyMode(mode); });

  const handleSprintRisk = () => {
    const sprint = sprints.find((s) => String(s.id) === String(sprintId)) || null;
    const sprintStories = sprint
      ? stories.filter((s) => String(s.sprintId) === String(sprint.id))
      : stories;
    return runAi('sprint-risk',
      () => api.aiSprintRisk(sprintId),
      () => sprintRisk(sprintStories, sprint),
      (res, mode) => {
        setRisk({
          level: res.level || res.riskLevel || 'Low',
          score: res.score ?? res.riskScore ?? 0,
          summary: res.summary || res.message || '',
          factors: res.factors || res.reasons || []
        });
        setRiskMode(mode);
      });
  };

  // Load risky modules once on open so the panel is never empty.
  const loadedRef = useRef(false);
  useEffect(() => {
    if (loadedRef.current) return;
    loadedRef.current = true;
    handleRisky();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const addCases = async (cases, indexes) => {
    setBusy('add');
    setError('');
    try {
      const count = await onAddTestCases(cases);
      setAdded((prev) => new Set([...prev, ...indexes]));
      setAddMessage(count + ' test case(s) added to the Test Cases page.');
    } catch (e) {
      setError('Could not add test cases: ' + e.message);
    } finally {
      setBusy('');
    }
  };

  return (
    <section data-testid="ai-insights-page">
      <h2>AI Insights</h2>
      <p className="subtitle">
        AI-assisted QA: generate test cases, check duplicate defects, recommend severity,
        find risky modules and assess sprint risk.
      </p>
      <p className="mode-note" data-testid="ai-mode-label">
        {demoMode
          ? 'Demo mode - ' + modeLabel('offline-demo')
          : 'Connected to backend - each result shows its mode (spring-ai or built-in-fallback).'}
      </p>
      {error && <p className="error" data-testid="ai-error">{error}</p>}

      <div className="panel" data-testid="ai-generate-panel">
        <h3>Generate Test Cases from Requirement</h3>
        <label className="field">
          <span>Requirement</span>
          <textarea data-testid="ai-requirement-input" rows="3" value={requirement}
                    onChange={(e) => setRequirement(e.target.value)}
                    placeholder="e.g. User should be able to reset password using email OTP" />
        </label>
        <button className="btn primary" data-testid="ai-generate-btn" disabled={busy === 'generate'}
                onClick={handleGenerate}>
          {busy === 'generate' ? 'Generating...' : 'Generate Test Cases'}
        </button>
        {generated && (
          <div className="ai-result" data-testid="ai-generated-list">
            <p className="hint">{modeLabel(genMode)} • {generated.length} test case(s) generated</p>
            <ul className="ai-case-list">
              {generated.map((tc, i) => (
                <li key={i} className="ai-case" data-testid="ai-generated-case">
                  <div>
                    <b>{tc.title}</b>
                    <span className={'badge badge-' + String(tc.type).toLowerCase()}>{tc.type}</span>
                    <span className={'badge badge-' + String(tc.priority).toLowerCase()}>{tc.priority}</span>
                    <span className="badge">{tc.module}</span>
                    {tc.expectedResult && <p className="hint">Expected: {tc.expectedResult}</p>}
                  </div>
                  <button className="btn small" data-testid="ai-add-testcase-btn"
                          disabled={added.has(i) || busy === 'add'}
                          onClick={() => addCases([tc], [i])}>
                    {added.has(i) ? 'Added ✓' : 'Add to Test Cases'}
                  </button>
                </li>
              ))}
            </ul>
            <div className="head-actions">
              <button className="btn secondary" data-testid="ai-add-all-btn"
                      disabled={busy === 'add' || generated.every((_, i) => added.has(i))}
                      onClick={() => addCases(
                        generated.filter((_, i) => !added.has(i)),
                        generated.map((_, i) => i).filter((i) => !added.has(i))
                      )}>
                Add All to Test Cases
              </button>
              {addMessage && (
                <>
                  <span className="hint" data-testid="ai-add-message">{addMessage}</span>
                  <button className="btn small" onClick={() => onNavigate('testcases')}>View Test Cases</button>
                </>
              )}
            </div>
          </div>
        )}
      </div>

      <div className="grid-2">
        <div className="panel" data-testid="ai-duplicate-panel">
          <h3>Duplicate Defect Checker</h3>
          <label className="field"><span>Defect title</span>
            <input data-testid="ai-duplicate-title" value={dupTitle}
                   onChange={(e) => setDupTitle(e.target.value)} />
          </label>
          <label className="field"><span>Description</span>
            <textarea data-testid="ai-duplicate-description" rows="2" value={dupDesc}
                      onChange={(e) => setDupDesc(e.target.value)} />
          </label>
          <button className="btn primary" data-testid="ai-duplicate-btn" disabled={busy === 'duplicate'}
                  onClick={handleDuplicates}>
            {busy === 'duplicate' ? 'Checking...' : 'Check Duplicates'}
          </button>
          {dupResults && (
            <div className="ai-result" data-testid="ai-duplicate-results">
              <p className="hint">{modeLabel(dupMode)}</p>
              {dupResults.length === 0
                ? <p>No similar existing defects found - safe to raise.</p>
                : (
                  <ul className="ai-case-list">
                    {dupResults.map((d, i) => (
                      <li key={i} className="ai-case">
                        <div>
                          <b>{d.title}</b>
                          <p className="hint">{[d.module, d.severity, d.status].filter(Boolean).join(' • ')}</p>
                        </div>
                        <span className={'badge ' + (d.similarityPercent >= 50 ? 'badge-fail' : 'badge-blocked')}>
                          {d.similarityPercent}% • {d.verdict}
                        </span>
                      </li>
                    ))}
                  </ul>
                )}
            </div>
          )}
        </div>

        <div className="panel" data-testid="ai-severity-panel">
          <h3>Severity Recommender</h3>
          <label className="field"><span>Defect title</span>
            <input data-testid="ai-severity-title" value={sevTitle}
                   onChange={(e) => setSevTitle(e.target.value)} />
          </label>
          <label className="field"><span>Description</span>
            <textarea data-testid="ai-severity-description" rows="2" value={sevDesc}
                      onChange={(e) => setSevDesc(e.target.value)} />
          </label>
          <button className="btn primary" data-testid="ai-severity-btn" disabled={busy === 'severity'}
                  onClick={handleSeverity}>
            {busy === 'severity' ? 'Analysing...' : 'Recommend Severity'}
          </button>
          {sevResult && (
            <div className="ai-result" data-testid="ai-severity-result">
              <p className="hint">{modeLabel(sevMode)}</p>
              <p>
                Recommended severity:{' '}
                <span className={'badge badge-' + sevResult.severity.toLowerCase()}>{sevResult.severity}</span>{' '}
                Priority: <span className={'badge badge-' + sevResult.priority.toLowerCase()}>{sevResult.priority}</span>
              </p>
              {sevResult.reason && <p className="hint">{sevResult.reason}</p>}
            </div>
          )}
        </div>

        <div className="panel" data-testid="ai-risky-panel">
          <h3>Risky Modules</h3>
          <button className="btn secondary" data-testid="ai-risky-btn" disabled={busy === 'risky'}
                  onClick={handleRisky}>
            {busy === 'risky' ? 'Analysing...' : 'Refresh Risky Modules'}
          </button>
          {risky && (
            <div className="ai-result" data-testid="ai-risky-list">
              <p className="hint">{modeLabel(riskyMode)}</p>
              {risky.map((m) => (
                <div className="bar-row" key={m.module}>
                  <span className="bar-label wide">{m.module}</span>
                  <div className="bar-track">
                    <div className="bar-fill" style={{
                      width: Math.min(100, m.riskScore) + '%',
                      background: m.level === 'High' ? '#ef4444' : m.level === 'Medium' ? '#f59e0b' : '#22c55e'
                    }} />
                  </div>
                  <span className="bar-value wide">{m.level} ({m.riskScore})</span>
                </div>
              ))}
              {risky.slice(0, 3).map((m) => (
                <p className="hint" key={'reason-' + m.module}>
                  <b>{m.module}:</b> {m.reason || (m.openDefects + ' open defect(s), ' + m.failed + ' failed case(s)')}
                </p>
              ))}
            </div>
          )}
        </div>

        <div className="panel" data-testid="ai-sprint-risk-panel">
          <h3>Sprint Risk Summary</h3>
          <label className="field"><span>Sprint</span>
            <select data-testid="ai-sprint-select" value={sprintId}
                    onChange={(e) => setSprintId(e.target.value)}>
              {sprints.length === 0 && <option value="">No sprints yet</option>}
              {sprints.map((s) => <option key={s.id} value={s.id}>{s.name} ({s.status})</option>)}
            </select>
          </label>
          <button className="btn primary" data-testid="ai-sprint-risk-btn" disabled={busy === 'sprint-risk'}
                  onClick={handleSprintRisk}>
            {busy === 'sprint-risk' ? 'Assessing...' : 'Assess Sprint Risk'}
          </button>
          {risk && (
            <div className="ai-result" data-testid="ai-sprint-risk-result">
              <p className="hint">{modeLabel(riskMode)}</p>
              <p>
                Risk level:{' '}
                <span className={'badge ' + (risk.level === 'High' ? 'badge-fail' : risk.level === 'Medium' ? 'badge-blocked' : 'badge-pass')}>
                  {risk.level} ({risk.score}/100)
                </span>
              </p>
              {risk.summary && <p>{risk.summary}</p>}
              {risk.factors.length > 0 && (
                <ul className="activity">
                  {risk.factors.map((f, i) => <li key={i}>{f}</li>)}
                </ul>
              )}
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
