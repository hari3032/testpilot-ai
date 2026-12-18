import React, { useCallback, useEffect, useRef, useState } from 'react';
import Dashboard from './components/Dashboard.jsx';
import CrudSection from './components/CrudSection.jsx';
import Chatbot from './components/Chatbot.jsx';
import AuthPage from './components/AuthPage.jsx';
import GlobalSearch from './components/GlobalSearch.jsx';
import SprintBoard from './components/SprintBoard.jsx';
import Reports from './components/Reports.jsx';
import AiInsights from './components/AiInsights.jsx';
import ActivityPage from './components/ActivityPage.jsx';
import { api, storedSession, clearSession } from './services/api.js';
import { loginUser, registerUser, logoutUser, canDelete, roleLabel } from './services/auth.js';
import {
  seedProjects, seedTestCases, seedDefects, seedStories, seedSprints,
  seedAuditEntries, seedExecutionHistory
} from './services/seedData.js';

const NAV = [
  { key: 'dashboard', label: 'Dashboard' },
  { key: 'projects', label: 'Projects' },
  { key: 'testcases', label: 'Test Cases' },
  { key: 'defects', label: 'Defects' },
  { key: 'board', label: 'Sprint Board' },
  { key: 'reports', label: 'Reports' },
  { key: 'ai', label: 'AI Insights' },
  { key: 'activity', label: 'Activity' },
  { key: 'chatbot', label: 'Ask TestPilot AI' }
];

const clone = (data) => JSON.parse(JSON.stringify(data));
const ENTITY_TYPES = { projects: 'Project', 'test-cases': 'TestCase', defects: 'Defect', stories: 'Story', sprints: 'Sprint' };

export default function App() {
  const [page, setPage] = useState('dashboard');
  const [user, setUser] = useState(null);
  const [demoMode, setDemoMode] = useState(false);
  const [loading, setLoading] = useState(true);
  const [projects, setProjects] = useState([]);
  const [testCases, setTestCases] = useState([]);
  const [defects, setDefects] = useState([]);
  const [stories, setStories] = useState([]);
  const [sprints, setSprints] = useState([]);
  const [activity, setActivity] = useState([]);
  const [refreshKey, setRefreshKey] = useState(0);
  const userRef = useRef(null);
  userRef.current = user;

  const loadDemoData = useCallback(() => {
    setProjects(clone(seedProjects));
    setTestCases(clone(seedTestCases));
    setDefects(clone(seedDefects));
    setStories(clone(seedStories));
    setSprints(clone(seedSprints));
    setActivity(clone(seedAuditEntries));
    setDemoMode(true);
  }, []);

  // Online load. Throws on network/HTTP failure so callers can fall back.
  const loadOnlineData = useCallback(async () => {
    const [p, t, d] = await Promise.all([
      api.getProjects({ size: 100 }), api.getTestCases({ size: 100 }), api.getDefects({ size: 100 })
    ]);
    const [st, sp, act] = await Promise.all([
      api.getStories({ size: 100 }).catch(() => ({ content: [] })),
      api.getSprints({ size: 100 }).catch(() => ({ content: [] })),
      api.activity(50).catch(() => [])
    ]);
    setProjects(p.content);
    setTestCases(t.content);
    setDefects(d.content);
    setStories(st.content);
    setSprints(sp.content);
    setActivity(Array.isArray(act) ? act : (act.content || []));
    setDemoMode(false);
    setRefreshKey((k) => k + 1);
  }, []);

  const enterApp = useCallback(async (loggedInUser, isDemo) => {
    setUser(loggedInUser);
    setPage('dashboard');
    if (isDemo) {
      loadDemoData();
      return;
    }
    try {
      await loadOnlineData();
    } catch (e) {
      if (e.status === 401) {
        clearSession();
        setUser(null);
        return;
      }
      // Backend went away after login: keep the session, show demo data.
      loadDemoData();
    }
  }, [loadDemoData, loadOnlineData]);

  // Restore session on first load; no token -> login screen (protected app).
  useEffect(() => {
    (async () => {
      const session = storedSession();
      if (!session) {
        setLoading(false);
        return;
      }
      if (session.demoMode) {
        setUser(session.user);
        loadDemoData();
        setLoading(false);
        return;
      }
      try {
        const me = await api.me();
        await enterApp(me.user || me, false);
      } catch (e) {
        if (e.isNetwork) {
          setUser(session.user);
          loadDemoData();
        } else {
          clearSession();
          setUser(null);
        }
      } finally {
        setLoading(false);
      }
    })();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const handleLogin = async (email, password) => {
    const { user: loggedIn, demoMode: isDemo } = await loginUser(email, password);
    await enterApp(loggedIn, isDemo);
  };

  const handleRegister = async (name, email, password, role) => {
    const { user: registered, demoMode: isDemo } = await registerUser(name, email, password, role);
    await enterApp(registered, isDemo);
  };

  const handleLogout = () => {
    logoutUser();
    setUser(null);
    setPage('dashboard');
    setProjects([]); setTestCases([]); setDefects([]);
    setStories([]); setSprints([]); setActivity([]);
  };

  const handleRefresh = async () => {
    if (demoMode) {
      setRefreshKey((k) => k + 1); // keep local demo edits; do not wipe them
      return;
    }
    try {
      await loadOnlineData();
    } catch (e) {
      if (e.status === 401) handleLogout();
      else loadDemoData();
    }
  };

  // Demo-mode actions append to the activity feed; online the backend audit
  // trail is the source of truth and replaces this on refresh.
  const appendActivity = useCallback((entityType, entityId, action, details) => {
    setActivity((prev) => [{
      id: 'local-' + Date.now() + '-' + Math.random().toString(36).slice(2, 7),
      entityType,
      entityId: entityId ?? null,
      action,
      actor: userRef.current ? userRef.current.name : 'Demo User',
      details,
      createdAt: new Date().toISOString()
    }, ...prev]);
  }, []);

  const refreshActivity = useCallback(async () => {
    if (demoMode) return;
    try {
      const act = await api.activity(50);
      setActivity(Array.isArray(act) ? act : (act.content || []));
    } catch (e) { /* keep current feed */ }
  }, [demoMode]);

  // Generic save/delete: REST APIs when the backend is up, local state in demo.
  const makeHandlers = (resource, items, setItems) => ({
    onSave: async (item) => {
      const payload = { ...item };
      ['projectId', 'linkedTestCaseId'].forEach((k) => {
        if (payload[k] === '' || payload[k] === undefined) payload[k] = null;
        else if (payload[k] !== null) payload[k] = Number(payload[k]);
      });
      const label = payload.name || payload.title || resource;
      if (!demoMode) {
        if (item.id) await api.update(resource, item.id, payload);
        else await api.create(resource, payload);
        appendActivity(ENTITY_TYPES[resource], item.id || null, item.id ? 'UPDATED' : 'CREATED',
          (item.id ? 'Updated ' : 'Created ') + '"' + label + '"');
        await loadOnlineData();
        return;
      }
      // Keep display names in sync in demo mode (backend does this via DTOs).
      if (resource === 'test-cases') {
        const p = projects.find((x) => x.id === payload.projectId);
        payload.projectName = p ? p.name : null;
      }
      if (resource === 'defects') {
        const t = testCases.find((x) => x.id === payload.linkedTestCaseId);
        payload.linkedTestCaseTitle = t ? t.title : null;
        if (!item.id && !payload.createdAt) payload.createdAt = new Date().toISOString();
      }
      if (item.id) {
        setItems(items.map((x) => (x.id === item.id ? { ...x, ...payload } : x)));
      } else {
        setItems([...items, { ...payload, id: Date.now() }]);
      }
      appendActivity(ENTITY_TYPES[resource], item.id || null, item.id ? 'UPDATED' : 'CREATED',
        (item.id ? 'Updated ' : 'Created ') + '"' + label + '"');
    },
    onDelete: async (id) => {
      const existing = items.find((x) => x.id === id);
      const label = existing ? (existing.name || existing.title) : resource;
      if (!demoMode) {
        await api.remove(resource, id);
        appendActivity(ENTITY_TYPES[resource], id, 'DELETED', 'Deleted "' + label + '"');
        await loadOnlineData();
        return;
      }
      setItems(items.filter((x) => x.id !== id));
      appendActivity(ENTITY_TYPES[resource], id, 'DELETED', 'Deleted "' + label + '"');
    }
  });

  // Server-side pagination fetcher for CrudSection (online mode).
  const fetchPageFor = (resource) => ({ page: p, size, sortBy, direction, search, filters }) => {
    const cleanFilters = {};
    Object.entries(filters || {}).forEach(([k, v]) => {
      if (v && v !== 'All') cleanFilters[k] = v;
    });
    return api.list(resource, { page: p, size, sortBy, direction, search, ...cleanFilters });
  };

  // --- Stories / sprints -----------------------------------------------------
  const normaliseStory = (item) => ({
    ...item,
    storyPoints: Number(item.storyPoints) || 0,
    sprintId: item.sprintId === '' || item.sprintId == null ? null : Number(item.sprintId),
    projectId: item.projectId === '' || item.projectId == null ? null : Number(item.projectId)
  });

  const saveStory = async (item) => {
    const payload = normaliseStory(item);
    if (!demoMode) {
      if (item.id) await api.update('stories', item.id, payload);
      else await api.create('stories', payload);
      appendActivity('Story', item.id || null, item.id ? 'UPDATED' : 'CREATED',
        (item.id ? 'Updated story "' : 'Created story "') + payload.title + '"');
      await loadOnlineData();
      return;
    }
    if (item.id) setStories(stories.map((s) => (s.id === item.id ? { ...s, ...payload } : s)));
    else setStories([...stories, { ...payload, id: Date.now() }]);
    appendActivity('Story', item.id || null, item.id ? 'UPDATED' : 'CREATED',
      (item.id ? 'Updated story "' : 'Created story "') + payload.title + '"');
  };

  const deleteStory = async (id) => {
    const existing = stories.find((s) => s.id === id);
    if (!demoMode) {
      await api.remove('stories', id);
      await loadOnlineData();
    } else {
      setStories(stories.filter((s) => s.id !== id));
    }
    appendActivity('Story', id, 'DELETED', 'Deleted story "' + (existing ? existing.title : id) + '"');
  };

  const moveStory = async (story, status) => {
    setStories((prev) => prev.map((s) => (s.id === story.id ? { ...s, status } : s)));
    appendActivity('Story', story.id, 'MOVED', 'Moved story "' + story.title + '" to ' + status);
    if (!demoMode) {
      try {
        await api.moveStory(story.id, status);
      } catch (e) {
        await loadOnlineData().catch(() => {});
        throw e;
      }
    }
  };

  const saveSprint = async (item) => {
    const payload = { ...item };
    if (!payload.startDate) payload.startDate = null;
    if (!payload.endDate) payload.endDate = null;
    if (!demoMode) {
      const created = await api.create('sprints', payload);
      appendActivity('Sprint', created && created.id, 'CREATED', 'Created sprint "' + payload.name + '"');
      await loadOnlineData();
      return created;
    }
    const created = { ...payload, id: Date.now() };
    setSprints([...sprints, created]);
    appendActivity('Sprint', created.id, 'CREATED', 'Created sprint "' + payload.name + '"');
    return created;
  };

  // --- AI-generated test cases -> Test Cases page ----------------------------
  const addGeneratedTestCases = async (cases) => {
    if (!cases.length) return 0;
    if (!demoMode) {
      for (const tc of cases) {
        // Sequential creates keep ordering and surface the first error.
        // eslint-disable-next-line no-await-in-loop
        await api.create('test-cases', { ...tc, projectId: null });
      }
      appendActivity('AI', null, 'CREATED', 'Added ' + cases.length + ' AI-generated test case(s)');
      await loadOnlineData();
      return cases.length;
    }
    const base = Date.now();
    setTestCases((prev) => [
      ...prev,
      ...cases.map((tc, i) => ({ ...tc, id: base + i, projectId: null, projectName: null }))
    ]);
    appendActivity('AI', null, 'CREATED', 'Added ' + cases.length + ' AI-generated test case(s)');
    return cases.length;
  };

  // --- Global search ----------------------------------------------------------
  const localSearch = (q) => {
    const needle = q.toLowerCase();
    const match = (item, fields) => fields.some((f) =>
      String(item[f] ?? '').toLowerCase().includes(needle));
    return {
      projects: projects.filter((p) => match(p, ['name', 'description', 'owner'])),
      testCases: testCases.filter((t) => match(t, ['title', 'module', 'status'])),
      defects: defects.filter((d) => match(d, ['title', 'module', 'status', 'severity'])),
      stories: stories.filter((s) => match(s, ['title', 'description', 'assignee', 'status']))
    };
  };

  const searchAll = async (q) => {
    if (demoMode) return localSearch(q);
    try {
      const res = await api.search(q);
      return {
        projects: res.projects || [],
        testCases: res.testCases || res['test-cases'] || [],
        defects: res.defects || [],
        stories: res.stories || []
      };
    } catch (e) {
      return localSearch(q);
    }
  };

  const projectOptions = [{ value: '', label: 'No project' },
    ...projects.map((p) => ({ value: p.id, label: p.name }))];
  const testCaseOptions = [{ value: '', label: 'No linked test case' },
    ...testCases.map((t) => ({ value: t.id, label: t.title }))];
  const opts = (list) => list.map((v) => ({ value: v, label: v }));
  const userCanDelete = canDelete(user);

  if (loading) {
    return <p className="loading" data-testid="app-loading">Loading TestPilot AI...</p>;
  }

  if (!user) {
    return <AuthPage onLogin={handleLogin} onRegister={handleRegister} />;
  }

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="logo" data-testid="app-logo">✈️ TestPilot <span>AI</span></div>
        <p className="tagline">Test Management &amp; Bug Tracking</p>
        <nav>
          {NAV.map((n) => (
            <button key={n.key} data-testid={'nav-' + n.key}
                    className={'nav-btn' + (page === n.key ? ' active' : '')}
                    onClick={() => setPage(n.key)}>
              {n.label}
            </button>
          ))}
        </nav>
        <div className="sidebar-foot">
          <p>Built by Hari Gowri Gari</p>
          <p>Java • Spring Boot • React • Selenium</p>
          <p>Role permissions are enforced in this UI and also by the backend API.</p>
        </div>
      </aside>

      <main className="main">
        <header className="topbar">
          <span data-testid="mode-banner" className={'mode ' + (demoMode ? 'demo' : 'live')}>
            {demoMode ? 'Demo mode - backend offline, showing local seed data'
              : 'Connected to Spring Boot backend'}
          </span>
          <GlobalSearch onSearch={searchAll} onNavigate={setPage} />
          <span className="user-chip" data-testid="user-chip">
            {user.name}
            <span className={'badge role-badge role-' + String(user.role).toLowerCase()}
                  data-testid="role-badge">
              {roleLabel(user.role)}
            </span>
          </span>
          <button className="btn secondary" onClick={handleRefresh}>Refresh</button>
          <button className="btn secondary" data-testid="logout-btn" onClick={handleLogout}>Logout</button>
        </header>

        {page === 'dashboard' && (
          <Dashboard projects={projects} testCases={testCases} defects={defects}
                     stories={stories} activity={activity} goTo={setPage} />
        )}

        {page === 'projects' && (
          <CrudSection
            title="Projects" subtitle="Applications under test."
            items={projects} addLabel="+ Add Project" testIdPrefix="projects"
            canDelete={userCanDelete} serverMode={!demoMode}
            fetchPage={fetchPageFor('projects')} refreshKey={refreshKey}
            columns={[
              { key: 'name', label: 'Project Name' },
              { key: 'description', label: 'Description' },
              { key: 'owner', label: 'Owner' },
              { key: 'status', label: 'Status', badge: true }
            ]}
            fields={[
              { key: 'name', label: 'Project Name', required: true },
              { key: 'description', label: 'Description', type: 'textarea' },
              { key: 'owner', label: 'Owner', defaultValue: 'Hari Gowri Gari' },
              { key: 'status', label: 'Status', type: 'select', defaultValue: 'Active',
                options: opts(['Active', 'Completed', 'On Hold']) }
            ]}
            filters={[{ key: 'status', label: 'Status', options: ['Active', 'Completed', 'On Hold'] }]}
            {...makeHandlers('projects', projects, setProjects)}
          />
        )}

        {page === 'testcases' && (
          <CrudSection
            title="Test Cases" subtitle="Functional, smoke, sanity and regression test cases."
            items={testCases} addLabel="+ Add Test Case" testIdPrefix="testcases"
            canDelete={userCanDelete} serverMode={!demoMode}
            fetchPage={fetchPageFor('test-cases')} refreshKey={refreshKey}
            columns={[
              { key: 'title', label: 'Title' },
              { key: 'module', label: 'Module' },
              { key: 'type', label: 'Type', badge: true },
              { key: 'priority', label: 'Priority', badge: true },
              { key: 'status', label: 'Status', badge: true },
              { key: 'projectName', label: 'Project' }
            ]}
            fields={[
              { key: 'title', label: 'Title', required: true },
              { key: 'module', label: 'Module' },
              { key: 'type', label: 'Type', type: 'select', defaultValue: 'Functional',
                options: opts(['Functional', 'Smoke', 'Sanity', 'Regression']) },
              { key: 'priority', label: 'Priority', type: 'select', defaultValue: 'Medium',
                options: opts(['High', 'Medium', 'Low']) },
              { key: 'status', label: 'Status', type: 'select', defaultValue: 'Not Run',
                options: opts(['Pass', 'Fail', 'Blocked', 'Not Run']) },
              { key: 'projectId', label: 'Project', type: 'select', defaultValue: '', options: projectOptions },
              { key: 'steps', label: 'Steps', type: 'textarea' },
              { key: 'expectedResult', label: 'Expected Result', type: 'textarea' }
            ]}
            filters={[
              { key: 'status', label: 'Status', options: ['Pass', 'Fail', 'Blocked', 'Not Run'] },
              { key: 'type', label: 'Type', options: ['Functional', 'Smoke', 'Sanity', 'Regression'] },
              { key: 'priority', label: 'Priority', options: ['High', 'Medium', 'Low'] }
            ]}
            {...makeHandlers('test-cases', testCases, setTestCases)}
          />
        )}

        {page === 'defects' && (
          <CrudSection
            title="Defects" subtitle="Bug tracking with the full defect life cycle."
            items={defects} addLabel="+ Raise Defect" testIdPrefix="defects"
            canDelete={userCanDelete} serverMode={!demoMode}
            fetchPage={fetchPageFor('defects')} refreshKey={refreshKey}
            columns={[
              { key: 'title', label: 'Title' },
              { key: 'module', label: 'Module' },
              { key: 'severity', label: 'Severity', badge: true },
              { key: 'priority', label: 'Priority', badge: true },
              { key: 'status', label: 'Status', badge: true },
              { key: 'linkedTestCaseTitle', label: 'Linked Test Case' }
            ]}
            fields={[
              { key: 'title', label: 'Title', required: true },
              { key: 'module', label: 'Module' },
              { key: 'severity', label: 'Severity', type: 'select', defaultValue: 'Major',
                options: opts(['Critical', 'Major', 'Minor', 'Trivial']) },
              { key: 'priority', label: 'Priority', type: 'select', defaultValue: 'Medium',
                options: opts(['High', 'Medium', 'Low']) },
              { key: 'status', label: 'Status (Bug Life Cycle)', type: 'select', defaultValue: 'New',
                options: opts(['New', 'Assigned', 'Open', 'Fixed', 'Retest', 'Closed', 'Reopened']) },
              { key: 'reportedBy', label: 'Reported By', defaultValue: user.name },
              { key: 'linkedTestCaseId', label: 'Linked Test Case', type: 'select', defaultValue: '', options: testCaseOptions },
              { key: 'description', label: 'Description', type: 'textarea' }
            ]}
            filters={[
              { key: 'status', label: 'Status', options: ['New', 'Assigned', 'Open', 'Fixed', 'Retest', 'Closed', 'Reopened'] },
              { key: 'severity', label: 'Severity', options: ['Critical', 'Major', 'Minor', 'Trivial'] }
            ]}
            {...makeHandlers('defects', defects, setDefects)}
          />
        )}

        {page === 'board' && (
          <SprintBoard stories={stories} sprints={sprints} projects={projects}
                       user={user} canDelete={userCanDelete}
                       onSaveStory={saveStory} onDeleteStory={deleteStory}
                       onMoveStory={moveStory} onSaveSprint={saveSprint} />
        )}

        {page === 'reports' && (
          <Reports projects={projects} testCases={testCases} defects={defects}
                   executionHistory={seedExecutionHistory} demoMode={demoMode} />
        )}

        {page === 'ai' && (
          <AiInsights defects={defects} testCases={testCases} stories={stories}
                      sprints={sprints} demoMode={demoMode}
                      onAddTestCases={addGeneratedTestCases} onNavigate={setPage} />
        )}

        {page === 'activity' && (
          <ActivityPage activity={activity} demoMode={demoMode} onRefresh={refreshActivity} />
        )}

        {page === 'chatbot' && <Chatbot demoMode={demoMode} />}

        <footer className="app-footer" data-testid="app-footer">
          TestPilot AI v2.0.0 • Built by Hari Gowri Gari (Java Full Stack + QA) •
          Role-based access: Delete is limited to Admin / QA Lead in this UI, and the
          backend API enforces the same roles server-side.
          {demoMode ? ' You are in offline Demo mode with local seed data.' : ''}
        </footer>
      </main>
    </div>
  );
}
