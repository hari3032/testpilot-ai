// Built-in QA assistant + AI fallback logic, used when the backend is offline
// (or when the backend itself reports mode "built-in-fallback").
// All functions here are pure and dependency-free, so they can be unit-tested
// directly in Node:  node --input-type=module -e "import('./src/services/aiFallback.js')..."

// ---------------------------------------------------------------------------
// Chatbot answers
// ---------------------------------------------------------------------------
export function localAiAnswer(raw) {
  const msg = (raw || '').trim();
  const lower = msg.toLowerCase();
  const topic = () => {
    const i = lower.lastIndexOf(' for ');
    return i >= 0 ? msg.substring(i + 5).replace(/[?.!]+$/, '').trim() : '';
  };

  if (lower.includes('bug life') || lower.includes('defect life')) {
    return 'Bug Life Cycle:\n1. New - tester logs the defect.\n2. Assigned - lead assigns to a developer.\n3. Open - developer starts fixing.\n4. Fixed - sent back for retest.\n5. Retest - tester verifies the fix.\n6. Closed - fix works.\n7. Reopened - fix fails, back to Open.\nYou can move defects through these statuses in the Defects module.';
  }
  if (lower.includes('stlc')) {
    return 'STLC - Software Testing Life Cycle:\n1. Requirement Analysis\n2. Test Planning\n3. Test Case Development\n4. Test Environment Setup\n5. Test Execution\n6. Test Cycle Closure\nEach phase has entry criteria, activities and exit criteria.';
  }
  if (lower.includes('smoke') && lower.includes('sanity')) {
    return 'Smoke vs Sanity:\n- Smoke: quick, wide check that the build is stable (app opens, login works). Done on every build.\n- Sanity: narrow, deep check that a specific fix works.\nMemory trick: smoke = breadth, sanity = depth.';
  }
  if (lower.includes('sprint risk') || lower.includes('sprint health')) {
    return 'Sprint risk checks:\n- Completion: story points Done vs total points in the sprint.\n- Work in flight: too many stories In Progress / In Review near sprint end is risky.\n- Open bugs and high-priority stories still in To Do raise the risk.\n- Unassigned stories usually slip.\nOpen the AI Insights page and run "Sprint risk summary" for a scored view of the current sprint board.';
  }
  if (lower.includes('duplicate')) {
    return 'Duplicate defect check:\nBefore raising a defect, search by module + keywords. TestPilot AI compares your title/description with existing defects using Jaccard similarity on word sets.\nTry it on the AI Insights page - "Duplicate defect checker".\nRule of thumb: 50%+ similarity is likely a duplicate; link instead of re-raising.';
  }
  if (lower.includes('regression')) {
    return 'Regression testing re-runs existing test cases after a change to confirm old features still work.\n- Keep a suite of high-priority cases.\n- Automate stable cases with Selenium + TestNG.\n- Run smoke first, then regression, before release.';
  }
  if (lower.includes('severity')) {
    return 'Choosing defect severity:\n- Critical: crash, data loss, login/payment fully broken.\n- Major: important feature broken, workaround exists.\n- Minor: small issue, does not block the user.\n- Trivial: cosmetic - spelling, alignment.\nSeverity = impact; priority = urgency to fix.\nTip: the AI Insights page has a severity recommender.';
  }
  if (lower.includes('bug report') || (lower.includes('draft') && lower.includes('defect'))) {
    const t = topic();
    return 'Bug report draft' + (t ? ' for: ' + t : '') + '\nTitle: [Module] Short summary\nEnvironment: Browser/OS, build version\nPreconditions: User logged in / test data ready\nSteps to Reproduce:\n  1. Go to the feature page\n  2. Perform the action\n  3. Observe the result\nExpected Result: What should happen\nActual Result: What actually happens\nSeverity: Major | Priority: High\nAttachment: Screenshot / video';
  }
  if (lower.includes('test case') || lower.includes('test scenario') || lower.includes('generate') || lower.includes('write test')) {
    const f = topic() || 'the feature';
    return 'Test scenarios for ' + f + ':\nPositive:\n1. Verify ' + f + ' works with valid input and shows success.\n2. Verify saved data displays correctly.\n3. Verify with different valid data sets (data-driven).\nNegative:\n4. Verify validation for empty mandatory fields.\n5. Verify invalid input is rejected gracefully.\n6. Verify duplicate submission creates no duplicates.\nUI:\n7. Verify labels/buttons are clear and aligned.\n8. Verify responsive layout on mobile and desktop.\nRegression:\n9. Verify related features still work.\n10. Verify search/filter returns correct results.\nTip: use AI Insights -> Generate test cases to add these to the Test Cases page.';
  }
  if (lower.includes('selenium') || lower.includes('automation')) {
    return 'Selenium tips used in this project:\n- Page Object Model: one Java class per page.\n- Explicit waits (WebDriverWait), never Thread.sleep.\n- TestNG @Test, @BeforeMethod and DataProvider for data-driven tests.\n- Screenshots on failure.\nSee the qa-automation folder for examples.';
  }
  if (lower === 'hi' || lower.startsWith('hello') || lower.startsWith('hi ')) {
    return 'Hello! I am TestPilot AI, your QA assistant.\nTry: "Generate test cases for login page", "Explain bug life cycle", "Draft a bug report for search not working", or "Smoke vs sanity testing".';
  }
  return 'I can help with QA topics. Try:\n- "Generate test scenarios for <feature>"\n- "Draft a bug report for <issue>"\n- "Explain STLC" / "Explain bug life cycle"\n- "How to choose severity?"\n- "Sprint risk" / "Selenium automation tips"\n(Demo mode: built-in assistant. Start the backend with OPENAI_API_KEY set to use a real AI model via Spring AI.)';
}

// ---------------------------------------------------------------------------
// Text helpers (shared by duplicate check)
// ---------------------------------------------------------------------------
const STOP_WORDS = new Set([
  'the', 'a', 'an', 'is', 'are', 'was', 'were', 'to', 'of', 'in', 'on', 'for',
  'and', 'or', 'with', 'when', 'after', 'before', 'not', 'no', 'it', 'this',
  'that', 'user', 'users', 'page', 'app', 'application'
]);

export function tokenize(text) {
  return new Set(
    String(text || '')
      .toLowerCase()
      .split(/[^a-z0-9]+/)
      .filter((w) => w.length > 2 && !STOP_WORDS.has(w))
  );
}

// Jaccard similarity between two token sets: |A n B| / |A u B|, in [0, 1].
export function jaccard(a, b) {
  if (!a.size || !b.size) return 0;
  let intersection = 0;
  a.forEach((w) => { if (b.has(w)) intersection += 1; });
  return intersection / (a.size + b.size - intersection);
}

// ---------------------------------------------------------------------------
// 1) Generate test cases from a requirement (rule-based fallback)
// ---------------------------------------------------------------------------
const MODULE_KEYWORDS = [
  ['Login', ['login', 'sign in', 'register', 'password', 'authentication']],
  ['Cart', ['cart', 'basket']],
  ['Checkout', ['checkout', 'coupon', 'discount']],
  ['Payments', ['payment', 'pay', 'card', 'upi']],
  ['Search', ['search', 'filter', 'sort']],
  ['Orders', ['order', 'delivery', 'tracking']],
  ['Wishlist', ['wishlist', 'favourite', 'favorite']],
  ['Reports', ['report', 'dashboard', 'chart', 'export']],
  ['Profile', ['profile', 'address', 'account settings']]
];

export function guessModule(text) {
  const lower = String(text || '').toLowerCase();
  for (const [module, keywords] of MODULE_KEYWORDS) {
    if (keywords.some((k) => lower.includes(k))) return module;
  }
  return 'General';
}

export function generateTestCases(requirement) {
  const raw = String(requirement || '').trim().replace(/\s+/g, ' ');
  const feature = raw
    ? raw.replace(/^(user should be able to|the user can|as a user,? i can|verify that)\s+/i, '')
        .replace(/[.!?]+$/, '')
    : 'the feature';
  const short = feature.length > 80 ? feature.slice(0, 80) + '...' : feature;
  const module = guessModule(raw);
  const cap = short.charAt(0).toUpperCase() + short.slice(1);

  const make = (title, type, priority, steps, expectedResult) => ({
    title, module, type, priority, steps, expectedResult, status: 'Not Run'
  });

  return [
    make('Verify ' + short + ' with valid input (happy path)', 'Smoke', 'High',
      '1. Open the ' + module + ' feature\n2. Enter valid data\n3. Submit / confirm',
      cap + ' completes successfully and a success message is shown'),
    make('Verify saved data is displayed correctly after ' + short, 'Functional', 'High',
      '1. Complete the flow with valid data\n2. Navigate away\n3. Return / reload the page',
      'Saved data is displayed correctly and matches the submitted values'),
    make('Verify validation when mandatory fields are empty', 'Functional', 'High',
      '1. Open the ' + module + ' form\n2. Leave mandatory fields empty\n3. Submit',
      'Field-level validation messages are shown and submission is blocked'),
    make('Verify invalid input is rejected gracefully', 'Functional', 'Medium',
      '1. Enter invalid / out-of-range values\n2. Submit',
      'A clear error message is shown; no crash and no partial data is saved'),
    make('Verify duplicate submission does not create duplicates', 'Functional', 'Medium',
      '1. Submit valid data\n2. Double-click submit / resubmit the same data',
      'Only one record is created; the second submission is ignored or rejected'),
    make('Verify boundary values for ' + short, 'Functional', 'Medium',
      '1. Try minimum allowed value\n2. Try maximum allowed value\n3. Try one step beyond each boundary',
      'Boundary values are accepted; values beyond the boundary are rejected with validation'),
    make('Verify ' + module + ' UI is responsive on mobile and desktop', 'Sanity', 'Low',
      '1. Open the feature on a mobile viewport\n2. Repeat on desktop\n3. Check labels, buttons and alignment',
      'Layout adapts without overlap; all actions remain reachable'),
    make('Verify related features still work after ' + short + ' (regression)', 'Regression', 'Medium',
      '1. Complete the ' + module + ' flow\n2. Open related modules\n3. Run key smoke checks',
      'Related features behave as before; no regression is introduced')
  ];
}

// ---------------------------------------------------------------------------
// 2) Duplicate-defect check (Jaccard similarity over title + description)
// ---------------------------------------------------------------------------
export function checkDuplicates(input, defects = []) {
  const title = typeof input === 'string' ? input : (input && input.title) || '';
  const description = typeof input === 'string' ? '' : (input && input.description) || '';
  const mine = tokenize(title + ' ' + description);
  if (!mine.size) return [];

  return defects
    .map((d) => {
      // Title similarity matters most for duplicates; long descriptions dilute
      // a plain Jaccard score, so take the stronger of the two signals.
      const fullScore = jaccard(mine, tokenize((d.title || '') + ' ' + (d.description || '')));
      const titleScore = jaccard(tokenize(title), tokenize(d.title || ''));
      const score = Math.max(fullScore, titleScore);
      return {
        id: d.id,
        title: d.title,
        module: d.module,
        severity: d.severity,
        status: d.status,
        score: Math.round(score * 1000) / 1000,
        similarityPercent: Math.round(score * 100),
        verdict: score >= 0.5 ? 'Likely duplicate'
          : score >= 0.3 ? 'Possibly related'
          : 'Low similarity'
      };
    })
    .filter((d) => d.score >= 0.15)
    .sort((a, b) => b.score - a.score)
    .slice(0, 5);
}

// ---------------------------------------------------------------------------
// 3) Severity recommender (keyword rules, impact based)
// ---------------------------------------------------------------------------
const SEVERITY_RULES = [
  {
    severity: 'Critical', priority: 'High',
    keywords: ['crash', 'data loss', 'security', 'password leak', 'cannot login', "can't login",
      'login broken', 'payment fails', 'payment failure', 'blank page', '500 error',
      'server error', 'charged twice', 'double charge', 'app closes'],
    reason: 'Crash / data-loss / security / core-flow (login or payment) impact - blocks all users.'
  },
  {
    severity: 'Major', priority: 'High',
    keywords: ['not working', 'fails', 'failure', 'error', 'incorrect', 'wrong total',
      'validation missing', 'no validation', 'broken', 'does nothing', 'stuck'],
    reason: 'An important feature is broken; a workaround may exist but the flow is affected.'
  },
  {
    severity: 'Trivial', priority: 'Low',
    keywords: ['typo', 'spelling', 'cosmetic', 'alignment', 'misaligned', 'color', 'colour',
      'overlap', 'spacing', 'label text'],
    reason: 'Cosmetic issue only - no functional impact on the user.'
  },
  {
    severity: 'Minor', priority: 'Medium',
    keywords: ['slow', 'delay', 'delayed', 'unclear message', 'confusing', 'minor'],
    reason: 'Small issue that does not block the user from completing the task.'
  }
];

export function recommendSeverity(input) {
  const title = typeof input === 'string' ? input : (input && input.title) || '';
  const description = typeof input === 'string' ? '' : (input && input.description) || '';
  const text = (title + ' ' + description).toLowerCase();

  for (const rule of SEVERITY_RULES) {
    const hit = rule.keywords.find((k) => text.includes(k));
    if (hit) {
      return { severity: rule.severity, priority: rule.priority, reason: rule.reason + ' (matched: "' + hit + '")' };
    }
  }
  return {
    severity: 'Major',
    priority: 'Medium',
    reason: 'No strong impact keywords found; defaulting to Major/Medium - confirm impact and workaround before saving.'
  };
}

// ---------------------------------------------------------------------------
// 4) Risky modules (open defects + failures + pass rate per module)
// ---------------------------------------------------------------------------
export function riskyModules(testCases = [], defects = []) {
  const modules = new Map();
  const entry = (name) => {
    const key = name || 'General';
    if (!modules.has(key)) {
      modules.set(key, { module: key, total: 0, passed: 0, failed: 0, blocked: 0, openDefects: 0, criticalOpen: 0, majorOpen: 0 });
    }
    return modules.get(key);
  };

  testCases.forEach((t) => {
    const m = entry(t.module);
    m.total += 1;
    if (t.status === 'Pass') m.passed += 1;
    if (t.status === 'Fail') m.failed += 1;
    if (t.status === 'Blocked') m.blocked += 1;
  });
  defects.forEach((d) => {
    if (d.status === 'Closed') return;
    const m = entry(d.module);
    m.openDefects += 1;
    if (d.severity === 'Critical') m.criticalOpen += 1;
    if (d.severity === 'Major') m.majorOpen += 1;
  });

  return [...modules.values()]
    .map((m) => {
      const executed = m.passed + m.failed + m.blocked;
      const passRate = executed === 0 ? 100 : Math.round((m.passed * 1000) / executed) / 10;
      const riskScore = Math.min(100, Math.round(
        m.openDefects * 10 + m.criticalOpen * 25 + m.majorOpen * 12 +
        m.failed * 15 + m.blocked * 8 + (100 - passRate) * 0.3
      ));
      const level = riskScore >= 50 ? 'High' : riskScore >= 25 ? 'Medium' : 'Low';
      const reasons = [];
      if (m.criticalOpen) reasons.push(m.criticalOpen + ' critical open defect(s)');
      if (m.majorOpen) reasons.push(m.majorOpen + ' major open defect(s)');
      if (m.failed) reasons.push(m.failed + ' failed test case(s)');
      if (m.blocked) reasons.push(m.blocked + ' blocked test case(s)');
      if (!reasons.length) reasons.push('No open defects or failures');
      return { ...m, passRate, riskScore, level, reason: reasons.join(', ') };
    })
    .sort((a, b) => b.riskScore - a.riskScore);
}

// ---------------------------------------------------------------------------
// 5) Sprint risk summary (completion, work in flight, bugs, unassigned)
// ---------------------------------------------------------------------------
export function sprintRisk(stories = [], sprint = null) {
  const totalStories = stories.length;
  const byStatus = (s) => stories.filter((x) => x.status === s);
  const done = byStatus('DONE');
  const inProgress = byStatus('IN_PROGRESS');
  const inReview = byStatus('IN_REVIEW');
  const todo = byStatus('TODO');
  const points = (list) => list.reduce((sum, x) => sum + (Number(x.storyPoints) || 0), 0);
  const totalPoints = points(stories);
  const donePoints = points(done);
  const completionPercent = totalPoints === 0 ? 0 : Math.round((donePoints * 1000) / totalPoints) / 10;
  const openBugs = stories.filter((x) => x.type === 'Bug' && x.status !== 'DONE');
  const highPriorityOpen = stories.filter((x) => x.priority === 'High' && x.status !== 'DONE');
  const unassigned = stories.filter((x) => !x.assignee && x.status !== 'DONE');

  let daysLeft = null;
  if (sprint && sprint.endDate) {
    daysLeft = Math.ceil((new Date(sprint.endDate).getTime() - Date.now()) / (24 * 60 * 60 * 1000));
  }

  const factors = [];
  let score = 0;
  if (totalStories === 0) {
    return {
      level: 'Low', score: 0, totalStories, doneStories: 0, totalPoints, donePoints,
      completionPercent, daysLeft,
      summary: 'No stories in this sprint yet - add stories to assess risk.',
      factors: ['Sprint has no stories']
    };
  }
  if (completionPercent < 40) { score += 30; factors.push('Only ' + completionPercent + '% of story points are Done'); }
  else if (completionPercent < 70) { score += 15; factors.push(completionPercent + '% of story points are Done'); }
  else factors.push(completionPercent + '% of story points are Done - good progress');

  const inFlight = inProgress.length + inReview.length;
  if (inFlight > Math.max(2, totalStories / 2)) {
    score += 20;
    factors.push(inFlight + ' stories in flight (In Progress + In Review) - WIP is high');
  } else if (inFlight > 0) {
    factors.push(inFlight + ' stor' + (inFlight === 1 ? 'y' : 'ies') + ' in flight');
  }
  if (todo.length && daysLeft !== null && daysLeft <= 3) {
    score += 25;
    factors.push(todo.length + ' stor' + (todo.length === 1 ? 'y' : 'ies') + ' still in To Do with ' + daysLeft + ' day(s) left');
  } else if (todo.length) {
    score += Math.min(15, todo.length * 5);
    factors.push(todo.length + ' stor' + (todo.length === 1 ? 'y' : 'ies') + ' still in To Do');
  }
  if (openBugs.length) { score += Math.min(25, openBugs.length * 12); factors.push(openBugs.length + ' open bug(s) in the sprint'); }
  if (highPriorityOpen.length) { score += Math.min(15, highPriorityOpen.length * 5); factors.push(highPriorityOpen.length + ' high-priority item(s) not Done'); }
  if (unassigned.length) { score += 10; factors.push(unassigned.length + ' unassigned item(s)'); }
  if (daysLeft !== null && daysLeft < 0 && done.length < totalStories) {
    score += 20;
    factors.push('Sprint end date has passed with work remaining');
  }

  score = Math.min(100, score);
  const level = score >= 55 ? 'High' : score >= 30 ? 'Medium' : 'Low';
  const summary = 'Sprint risk is ' + level + ' (' + score + '/100): ' + done.length + '/' + totalStories +
    ' stories Done, ' + donePoints + '/' + totalPoints + ' points (' + completionPercent + '%)' +
    (daysLeft !== null ? ', ' + daysLeft + ' day(s) to sprint end.' : '.');

  return {
    level, score, summary, factors, totalStories, doneStories: done.length,
    totalPoints, donePoints, completionPercent, daysLeft
  };
}
