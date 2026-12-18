import React, { useEffect, useRef, useState } from 'react';

// Global search in the header: searches projects, test cases, defects and
// stories (GET /api/search when online, local state in demo mode - App.jsx
// decides). Clicking a result navigates to that module page.
const GROUPS = [
  { key: 'projects', label: 'Projects', page: 'projects', titleOf: (x) => x.name, subOf: (x) => x.status },
  { key: 'testCases', label: 'Test Cases', page: 'testcases', titleOf: (x) => x.title, subOf: (x) => x.module + ' • ' + x.status },
  { key: 'defects', label: 'Defects', page: 'defects', titleOf: (x) => x.title, subOf: (x) => x.module + ' • ' + x.severity + ' • ' + x.status },
  { key: 'stories', label: 'Stories', page: 'board', titleOf: (x) => x.title, subOf: (x) => x.type + ' • ' + x.status }
];

export default function GlobalSearch({ onSearch, onNavigate }) {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState(null);
  const [open, setOpen] = useState(false);
  const [busy, setBusy] = useState(false);
  const searchRef = useRef(onSearch);
  searchRef.current = onSearch;

  useEffect(() => {
    const q = query.trim();
    if (q.length < 2) {
      setResults(null);
      setOpen(false);
      return undefined;
    }
    setBusy(true);
    const timer = setTimeout(async () => {
      try {
        const res = await searchRef.current(q);
        setResults(res);
        setOpen(true);
      } catch (e) {
        setResults({ projects: [], testCases: [], defects: [], stories: [] });
        setOpen(true);
      } finally {
        setBusy(false);
      }
    }, 300);
    return () => clearTimeout(timer);
  }, [query]);

  const total = results
    ? GROUPS.reduce((sum, g) => sum + (results[g.key] || []).length, 0)
    : 0;

  const choose = (page) => {
    setOpen(false);
    setQuery('');
    setResults(null);
    onNavigate(page);
  };

  return (
    <div className="global-search">
      <input data-testid="global-search-input" className="global-search-input"
             placeholder="Search projects, test cases, defects, stories..."
             value={query}
             onChange={(e) => setQuery(e.target.value)}
             onFocus={() => { if (results) setOpen(true); }}
             onBlur={() => setTimeout(() => setOpen(false), 200)} />
      {open && results && (
        <div className="search-results" data-testid="global-search-results">
          {busy && <p className="search-empty">Searching...</p>}
          {!busy && total === 0 && <p className="search-empty">No results for “{query.trim()}”.</p>}
          {GROUPS.map((g) => {
            const items = results[g.key] || [];
            if (!items.length) return null;
            return (
              <div key={g.key} className="search-group" data-testid={'search-group-' + g.key}>
                <h4>{g.label}</h4>
                {items.slice(0, 5).map((item) => (
                  <button key={g.key + item.id} type="button" className="search-item"
                          data-testid="search-result-item"
                          onMouseDown={(e) => e.preventDefault()}
                          onClick={() => choose(g.page)}>
                    <span className="search-item-title">{g.titleOf(item)}</span>
                    <span className="search-item-sub">{g.subOf(item)}</span>
                  </button>
                ))}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
