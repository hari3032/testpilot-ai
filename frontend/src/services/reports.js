// Report computations (pure functions). Used in demo mode and as a fallback
// when a report endpoint is unavailable; online mode prefers the backend
// /api/reports/* endpoints and normalises their responses into these shapes.

const DAY = 24 * 60 * 60 * 1000;
export const SEVERITIES = ['Critical', 'Major', 'Minor', 'Trivial'];
export const AGEING_BUCKETS = ['0-3 days', '4-7 days', '8-14 days', '15-30 days', '30+ days'];

const round1 = (n) => Math.round(n * 10) / 10;

export function computeSummary({ projects = [], testCases = [], defects = [] }) {
  const passed = testCases.filter((t) => t.status === 'Pass').length;
  const failed = testCases.filter((t) => t.status === 'Fail').length;
  const blocked = testCases.filter((t) => t.status === 'Blocked').length;
  const executed = passed + failed + blocked;
  const openDefects = defects.filter((d) => d.status !== 'Closed').length;
  const closedDefects = defects.length - openDefects;
  const reopenedDefects = defects.filter(
    (d) => d.status === 'Reopened' || (d.reopenedCount || 0) > 0
  ).length;
  const productionDefects = defects.filter((d) => d.foundIn === 'Production').length;
  // Leakage proxy: share of defects that escaped to production when that data
  // exists, otherwise the reopened share. Labelled honestly in the UI.
  const leakagePercent = defects.length === 0 ? 0
    : round1(((productionDefects || reopenedDefects) * 100) / defects.length);

  return {
    totalProjects: projects.length,
    totalTestCases: testCases.length,
    passed, failed, blocked,
    notRun: testCases.length - executed,
    passRate: executed === 0 ? 0 : round1((passed * 100) / executed),
    totalDefects: defects.length,
    openDefects,
    closedDefects,
    reopenedDefects,
    productionDefects,
    leakagePercent,
    // Defect density: defects per project (no KLOC data in this project).
    defectDensity: projects.length === 0 ? 0 : round1(defects.length / projects.length)
  };
}

export function computeModulePassRate(testCases = []) {
  const byModule = new Map();
  testCases.forEach((t) => {
    const key = t.module || 'General';
    if (!byModule.has(key)) {
      byModule.set(key, { module: key, total: 0, passed: 0, failed: 0, blocked: 0, notRun: 0 });
    }
    const m = byModule.get(key);
    m.total += 1;
    if (t.status === 'Pass') m.passed += 1;
    else if (t.status === 'Fail') m.failed += 1;
    else if (t.status === 'Blocked') m.blocked += 1;
    else m.notRun += 1;
  });
  return [...byModule.values()]
    .map((m) => {
      const executed = m.passed + m.failed + m.blocked;
      return { ...m, executed, passRate: executed === 0 ? 0 : round1((m.passed * 100) / executed) };
    })
    .sort((a, b) => a.passRate - b.passRate);
}

export function computeSeverityDistribution(defects = []) {
  return SEVERITIES.map((severity) => ({
    severity,
    count: defects.filter((d) => d.severity === severity).length,
    open: defects.filter((d) => d.severity === severity && d.status !== 'Closed').length
  }));
}

export function computeDefectAgeing(defects = [], now = Date.now()) {
  const counts = AGEING_BUCKETS.map((bucket) => ({ bucket, count: 0 }));
  defects
    .filter((d) => d.status !== 'Closed' && d.createdAt)
    .forEach((d) => {
      const ageDays = Math.max(0, Math.floor((now - new Date(d.createdAt).getTime()) / DAY));
      const idx = ageDays <= 3 ? 0 : ageDays <= 7 ? 1 : ageDays <= 14 ? 2 : ageDays <= 30 ? 3 : 4;
      counts[idx].count += 1;
    });
  return counts;
}

export function computeExecutionTrend(executionHistory = []) {
  return executionHistory.slice(-14).map((d) => ({
    date: d.date,
    executed: d.executed ?? ((d.passed || 0) + (d.failed || 0)),
    passed: d.passed || 0,
    failed: d.failed || 0
  }));
}

export function computeReportData({ projects, testCases, defects, executionHistory }) {
  return {
    summary: computeSummary({ projects, testCases, defects }),
    modulePassRate: computeModulePassRate(testCases),
    severityDistribution: computeSeverityDistribution(defects),
    defectAgeing: computeDefectAgeing(defects),
    executionTrend: computeExecutionTrend(executionHistory)
  };
}

// --- CSV export (generated in the frontend) ---------------------------------
const csvCell = (v) => {
  const s = String(v ?? '');
  return /[",\n]/.test(s) ? '"' + s.replace(/"/g, '""') + '"' : s;
};
const csvRow = (cells) => cells.map(csvCell).join(',');

export function buildReportCsv(report) {
  const s = report.summary;
  const lines = [
    'TestPilot AI - QA Report',
    'Generated,' + new Date().toISOString(),
    '',
    'Summary',
    csvRow(['Metric', 'Value']),
    csvRow(['Total projects', s.totalProjects]),
    csvRow(['Total test cases', s.totalTestCases]),
    csvRow(['Passed', s.passed]),
    csvRow(['Failed', s.failed]),
    csvRow(['Blocked', s.blocked]),
    csvRow(['Not run', s.notRun]),
    csvRow(['Pass rate (%)', s.passRate]),
    csvRow(['Total defects', s.totalDefects]),
    csvRow(['Open defects', s.openDefects]),
    csvRow(['Closed defects', s.closedDefects]),
    csvRow(['Reopened defects', s.reopenedDefects]),
    csvRow(['Leakage proxy (%)', s.leakagePercent]),
    csvRow(['Defect density (defects per project)', s.defectDensity]),
    '',
    'Module-wise pass rate',
    csvRow(['Module', 'Total', 'Passed', 'Failed', 'Blocked', 'Not run', 'Pass rate (%)']),
    ...report.modulePassRate.map((m) =>
      csvRow([m.module, m.total, m.passed, m.failed, m.blocked, m.notRun, m.passRate])),
    '',
    'Severity distribution',
    csvRow(['Severity', 'Total', 'Open']),
    ...report.severityDistribution.map((x) => csvRow([x.severity, x.count, x.open])),
    '',
    'Defect ageing (open defects)',
    csvRow(['Age bucket', 'Count']),
    ...report.defectAgeing.map((x) => csvRow([x.bucket, x.count])),
    '',
    'Execution trend (last 14 days)',
    csvRow(['Date', 'Executed', 'Passed', 'Failed']),
    ...report.executionTrend.map((x) => csvRow([x.date, x.executed, x.passed, x.failed]))
  ];
  return lines.join('\n');
}
