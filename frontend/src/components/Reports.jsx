import React, { useEffect, useMemo, useState } from 'react';
import { api } from '../services/api.js';
import { computeReportData, buildReportCsv, SEVERITIES, AGEING_BUCKETS } from '../services/reports.js';

// Reports page: summary cards, module-wise pass rate, severity distribution,
// defect ageing and a 14-day execution trend (plain CSS/SVG bars, no chart
// library). Online it uses GET /api/reports/* and normalises the responses;
// in demo mode (or if an endpoint fails) it computes from local data.
const asArray = (data, keys) => {
  if (Array.isArray(data)) return data;
  if (data && typeof data === 'object') {
    for (const k of keys) if (Array.isArray(data[k])) return data[k];
    // Object map like { Critical: 2, Major: 3 }
    return Object.entries(data)
      .filter(([, v]) => typeof v === 'number')
      .map(([k, v]) => ({ key: k, count: v }));
  }
  return null;
};

function normaliseModulePassRate(data, fallback) {
  const rows = asArray(data, ['modules', 'modulePassRate', 'content']);
  if (!rows || !rows.length) return fallback;
  return rows.map((r) => ({
    module: r.module || r.name || r.key || 'General',
    total: r.total ?? r.totalTestCases ?? 0,
    passed: r.passed ?? r.pass ?? 0,
    failed: r.failed ?? r.fail ?? 0,
    blocked: r.blocked ?? 0,
    notRun: r.notRun ?? 0,
    passRate: r.passRate ?? r.passPercentage ?? 0
  }));
}

function normaliseSeverity(data, fallback) {
  const rows = asArray(data, ['severities', 'severityDistribution', 'content']);
  if (!rows || !rows.length) return fallback;
  return SEVERITIES.map((severity) => {
    const row = rows.find((r) => (r.severity || r.key || r.name) === severity) || {};
    return { severity, count: row.count ?? row.total ?? 0, open: row.open ?? row.openCount ?? row.count ?? 0 };
  });
}

function normaliseAgeing(data, fallback) {
  const rows = asArray(data, ['buckets', 'defectAgeing', 'ageing', 'content']);
  if (!rows || !rows.length) return fallback;
  return AGEING_BUCKETS.map((bucket) => {
    const row = rows.find((r) => (r.bucket || r.range || r.key) === bucket) || {};
    return { bucket, count: row.count ?? row.total ?? 0 };
  });
}

function normaliseTrend(data, fallback) {
  const rows = asArray(data, ['trend', 'executionTrend', 'days', 'content']);
  if (!rows || !rows.length) return fallback;
  return rows.slice(-14).map((r) => ({
    date: r.date || r.day || '',
    executed: r.executed ?? r.total ?? ((r.passed || 0) + (r.failed || 0)),
    passed: r.passed ?? r.pass ?? 0,
    failed: r.failed ?? r.fail ?? 0
  }));
}

function BarRow({ label, value, max, display, color }) {
  return (
    <div className="bar-row">
      <span className="bar-label wide">{label}</span>
      <div className="bar-track">
        <div className="bar-fill" style={{ width: (max ? (value * 100) / max : 0) + '%', background: color }} />
      </div>
      <span className="bar-value wide">{display}</span>
    </div>
  );
}

export default function Reports({ projects, testCases, defects, executionHistory, demoMode }) {
  const local = useMemo(
    () => computeReportData({ projects, testCases, defects, executionHistory }),
    [projects, testCases, defects, executionHistory]
  );
  const [remote, setRemote] = useState(null);
  const [source, setSource] = useState(demoMode ? 'demo' : 'loading');

  useEffect(() => {
    if (demoMode) {
      setRemote(null);
      setSource('demo');
      return undefined;
    }
    let cancelled = false;
    (async () => {
      const [summary, moduleRate, ageing, trend, severity] = await Promise.allSettled([
        api.reportSummary(), api.reportModulePassRate(), api.reportDefectAgeing(),
        api.reportExecutionTrend(), api.reportSeverityDistribution()
      ]);
      if (cancelled) return;
      const value = (r) => (r.status === 'fulfilled' ? r.value : null);
      const summaryData = value(summary);
      const mergedSummary = { ...local.summary };
      if (summaryData && typeof summaryData === 'object') {
        Object.keys(mergedSummary).forEach((k) => {
          if (typeof summaryData[k] === 'number') mergedSummary[k] = summaryData[k];
        });
      }
      setRemote({
        summary: mergedSummary,
        modulePassRate: normaliseModulePassRate(value(moduleRate), local.modulePassRate),
        defectAgeing: normaliseAgeing(value(ageing), local.defectAgeing),
        executionTrend: normaliseTrend(value(trend), local.executionTrend),
        severityDistribution: normaliseSeverity(value(severity), local.severityDistribution)
      });
      setSource([summary, moduleRate, ageing, trend, severity].some((r) => r.status === 'fulfilled')
        ? 'backend' : 'fallback');
    })();
    return () => { cancelled = true; };
    // local is only a fallback base; refetch when mode/data identity changes
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [demoMode, projects, testCases, defects]);

  const report = remote || local;
  const s = report.summary;
  const maxModuleRate = 100;
  const maxSeverity = Math.max(1, ...report.severityDistribution.map((x) => x.count));
  const maxAgeing = Math.max(1, ...report.defectAgeing.map((x) => x.count));
  const trend = report.executionTrend;
  const maxTrend = Math.max(1, ...trend.map((d) => Math.max(d.passed, d.failed, d.executed)));

  const cards = [
    { label: 'Pass Rate', value: s.passRate + '%', cls: 'green', testId: 'report-pass-rate' },
    { label: 'Open Defects', value: s.openDefects, cls: 'red', testId: 'report-open-defects' },
    { label: 'Closed Defects', value: s.closedDefects, cls: 'green', testId: 'report-closed-defects' },
    { label: 'Defect Density (per project)', value: s.defectDensity, testId: 'report-defect-density' },
    { label: 'Reopened Defects', value: s.reopenedDefects, cls: 'amber', testId: 'report-reopened' },
    { label: 'Leakage Proxy', value: s.leakagePercent + '%', cls: 'amber', testId: 'report-leakage' }
  ];

  const exportCsv = () => {
    const blob = new Blob([buildReportCsv(report)], { type: 'text/csv;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'testpilot-report.csv';
    document.body.appendChild(a);
    a.click();
    a.remove();
    URL.revokeObjectURL(url);
  };

  // SVG trend chart geometry
  const W = 560; const H = 190; const PAD = 28;
  const slot = trend.length ? (W - PAD * 2) / trend.length : 0;
  const barW = Math.max(4, slot / 3);
  const y = (v) => H - PAD - (v / maxTrend) * (H - PAD * 2);

  return (
    <section data-testid="reports-page">
      <div className="section-head">
        <div>
          <h2>Reports</h2>
          <p className="subtitle">
            QA metrics for release decisions.{' '}
            {source === 'demo' && '(Demo mode: computed from local seed data)'}
            {source === 'backend' && '(Source: Spring Boot /api/reports endpoints)'}
            {source === 'fallback' && '(Report endpoints unavailable: computed from loaded data)'}
            {source === 'loading' && '(Loading report endpoints...)'}
          </p>
        </div>
        <button className="btn primary" data-testid="reports-export-btn" onClick={exportCsv}>
          Export CSV
        </button>
      </div>

      <div className="cards" data-testid="report-summary">
        {cards.map((c) => (
          <div className="card" key={c.label} data-testid={c.testId}>
            <div className={'card-value ' + (c.cls || '')}>{c.value}</div>
            <div className="card-label">{c.label}</div>
          </div>
        ))}
      </div>
      <p className="hint">
        Defect density = total defects / projects (no KLOC data). Leakage proxy = share of defects
        found in production when recorded, otherwise the reopened-defect share.
      </p>

      <div className="grid-2">
        <div className="panel" data-testid="report-module-pass-rate">
          <h3>Module-wise Pass Rate</h3>
          {report.modulePassRate.map((m) => (
            <BarRow key={m.module} label={m.module} value={m.passRate} max={maxModuleRate}
                    display={m.passRate + '% (' + m.passed + '/' + (m.passed + m.failed + m.blocked) + ')'}
                    color={m.passRate >= 80 ? '#22c55e' : m.passRate >= 50 ? '#f59e0b' : '#ef4444'} />
          ))}
          {report.modulePassRate.length === 0 && <p className="hint">No test cases yet.</p>}
        </div>

        <div className="panel" data-testid="report-severity-distribution">
          <h3>Severity Distribution</h3>
          {report.severityDistribution.map((x) => (
            <BarRow key={x.severity} label={x.severity} value={x.count} max={maxSeverity}
                    display={x.count + ' (' + x.open + ' open)'} color="#f59e0b" />
          ))}
        </div>

        <div className="panel" data-testid="report-defect-ageing">
          <h3>Defect Ageing (open defects)</h3>
          {report.defectAgeing.map((x) => (
            <BarRow key={x.bucket} label={x.bucket} value={x.count} max={maxAgeing}
                    display={String(x.count)} color="#0284c7" />
          ))}
          <p className="hint">Older open defects need triage - ageing is a release-risk signal.</p>
        </div>

        <div className="panel" data-testid="report-execution-trend">
          <h3>Execution Trend (last 14 days)</h3>
          {trend.length === 0 ? <p className="hint">No execution history yet.</p> : (
            <>
              <svg className="trend-chart" viewBox={'0 0 ' + W + ' ' + H} role="img"
                   aria-label="Test execution trend for the last 14 days">
                <line x1={PAD} y1={H - PAD} x2={W - PAD} y2={H - PAD} stroke="#cbd5e1" />
                {trend.map((d, i) => {
                  const cx = PAD + slot * i + slot / 2;
                  return (
                    <g key={d.date + i}>
                      <rect x={cx - barW - 1} y={y(d.passed)} width={barW}
                            height={H - PAD - y(d.passed)} fill="#22c55e" rx="2">
                        <title>{d.date}: {d.passed} passed</title>
                      </rect>
                      <rect x={cx + 1} y={y(d.failed)} width={barW}
                            height={H - PAD - y(d.failed)} fill="#ef4444" rx="2">
                        <title>{d.date}: {d.failed} failed</title>
                      </rect>
                      {i % 2 === 0 && (
                        <text x={cx} y={H - PAD + 16} textAnchor="middle" fontSize="10" fill="#64748b">
                          {String(d.date).slice(5)}
                        </text>
                      )}
                    </g>
                  );
                })}
              </svg>
              <p className="hint">
                <span className="legend-dot" style={{ background: '#22c55e' }} /> Passed{' '}
                <span className="legend-dot" style={{ background: '#ef4444' }} /> Failed
              </p>
            </>
          )}
        </div>
      </div>
    </section>
  );
}
