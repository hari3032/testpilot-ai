import React from 'react';

// QA metrics dashboard. Values are computed from live state, so they stay
// correct in both backend mode and demo mode.
export default function Dashboard({ projects, testCases, defects, stories = [], activity = [], goTo }) {
  const count = (list, key, value) => list.filter((x) => x[key] === value).length;
  const passed = count(testCases, 'status', 'Pass');
  const failed = count(testCases, 'status', 'Fail');
  const blocked = count(testCases, 'status', 'Blocked');
  const notRun = count(testCases, 'status', 'Not Run');
  const executed = passed + failed + blocked;
  const passRate = executed === 0 ? 0 : Math.round((passed * 1000) / executed) / 10;
  const openDefects = defects.filter((d) => d.status !== 'Closed');
  const severities = ['Critical', 'Major', 'Minor', 'Trivial'];
  const maxSeverity = Math.max(1, ...severities.map((s) => count(openDefects, 'severity', s)));

  const cards = [
    { label: 'Projects', value: projects.length, testId: 'stat-projects' },
    { label: 'Total Test Cases', value: testCases.length, testId: 'stat-total-cases' },
    { label: 'Passed', value: passed, cls: 'green', testId: 'stat-passed' },
    { label: 'Failed', value: failed, cls: 'red', testId: 'stat-failed' },
    { label: 'Blocked', value: blocked, cls: 'amber', testId: 'stat-blocked' },
    { label: 'Not Run', value: notRun, cls: 'grey', testId: 'stat-not-run' },
    { label: 'Open Defects', value: openDefects.length, cls: 'red', testId: 'stat-open-defects' },
    { label: 'Pass Rate', value: passRate + '%', cls: 'green', testId: 'stat-pass-rate' }
  ];

  const statusBars = [
    { label: 'Pass', value: passed, color: '#22c55e' },
    { label: 'Fail', value: failed, color: '#ef4444' },
    { label: 'Blocked', value: blocked, color: '#f59e0b' },
    { label: 'Not Run', value: notRun, color: '#94a3b8' }
  ];
  const maxBar = Math.max(1, ...statusBars.map((b) => b.value));

  return (
    <section data-testid="dashboard-page">
      <h2>QA Dashboard</h2>
      <p className="subtitle">Test execution and defect health at a glance.</p>

      <div className="cards">
        {cards.map((c) => (
          <div className="card" key={c.label} data-testid={c.testId}>
            <div className={'card-value ' + (c.cls || '')}>{c.value}</div>
            <div className="card-label">{c.label}</div>
          </div>
        ))}
      </div>

      <div className="grid-2">
        <div className="panel">
          <h3>Test Case Status</h3>
          {statusBars.map((b) => (
            <div className="bar-row" key={b.label}>
              <span className="bar-label">{b.label}</span>
              <div className="bar-track">
                <div className="bar-fill" style={{ width: (b.value * 100) / maxBar + '%', background: b.color }} />
              </div>
              <span className="bar-value">{b.value}</span>
            </div>
          ))}
          <p className="hint">Pass rate is calculated on executed cases (Pass + Fail + Blocked).</p>
        </div>

        <div className="panel">
          <h3>Open Defects by Severity</h3>
          {severities.map((s) => {
            const v = count(openDefects, 'severity', s);
            return (
              <div className="bar-row" key={s}>
                <span className="bar-label">{s}</span>
                <div className="bar-track">
                  <div className="bar-fill severity" style={{ width: (v * 100) / maxSeverity + '%' }} />
                </div>
                <span className="bar-value">{v}</span>
              </div>
            );
          })}
          <button className="btn secondary" onClick={() => goTo('defects')}>View Defects</button>
        </div>
      </div>

      {stories.length > 0 && (
        <div className="panel" data-testid="dashboard-sprint-panel">
          <h3>Sprint Progress</h3>
          {(() => {
            const totalPoints = stories.reduce((sum, s) => sum + (Number(s.storyPoints) || 0), 0);
            const donePoints = stories.filter((s) => s.status === 'DONE')
              .reduce((sum, s) => sum + (Number(s.storyPoints) || 0), 0);
            const pct = totalPoints === 0 ? 0 : Math.round((donePoints * 100) / totalPoints);
            const doneCount = stories.filter((s) => s.status === 'DONE').length;
            return (
              <>
                <div className="bar-row">
                  <span className="bar-label">Stories</span>
                  <div className="bar-track">
                    <div className="bar-fill" style={{ width: pct + '%', background: '#22c55e' }} />
                  </div>
                  <span className="bar-value wide">{doneCount}/{stories.length} done • {donePoints}/{totalPoints} pts ({pct}%)</span>
                </div>
                <button className="btn secondary" onClick={() => goTo('board')}>Open Sprint Board</button>
                <button className="btn secondary" style={{ marginLeft: 8 }} onClick={() => goTo('reports')}>View Reports</button>
              </>
            );
          })()}
        </div>
      )}

      <div className="panel">
        <h3>Recent Activity</h3>
        <ul className="activity" data-testid="recent-activity">
          {activity.length > 0
            ? activity.slice(0, 6).map((e, i) => (
              <li key={'act' + (e.id ?? i)}>
                <b>{e.actor || e.changedBy || 'System'}</b> — {e.details || e.description || e.action}
              </li>
            ))
            : (
              <>
                {testCases.slice(-4).reverse().map((t) => (
                  <li key={'tc' + t.id}>Test case “{t.title}” is <b>{t.status}</b></li>
                ))}
                {defects.slice(-4).reverse().map((d) => (
                  <li key={'df' + d.id}>Defect “{d.title}” is <b>{d.status}</b> ({d.severity})</li>
                ))}
              </>
            )}
        </ul>
        <button className="btn secondary" onClick={() => goTo('activity')}>View Activity</button>
      </div>
    </section>
  );
}
