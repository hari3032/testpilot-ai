import React, { useEffect, useMemo, useRef, useState } from 'react';

// Reusable CRUD section (search + filter + sort + pagination + table +
// add/edit form + delete). Projects, Test Cases and Defects are configured
// from App.jsx.
// - Online: pagination/sorting/search/filters are sent to the backend as
//   query params via fetchPage({ page, size, sortBy, direction, search, filters }).
// - Demo mode: the same controls work client-side on the local items.
// Delete buttons render only when canDelete (Admin / QA Lead roles).
export default function CrudSection({ title, subtitle, items, columns, fields, filters,
                                      onSave, onDelete, addLabel, testIdPrefix,
                                      canDelete = true, serverMode = false,
                                      fetchPage = null, refreshKey = 0 }) {
  const [search, setSearch] = useState('');
  const [filterValues, setFilterValues] = useState({});
  const [editing, setEditing] = useState(null); // null = closed, {} = new, item = edit
  const [error, setError] = useState('');
  const [page, setPage] = useState(0);
  const [size, setSize] = useState(5);
  const [sortBy, setSortBy] = useState(columns[0].key);
  const [direction, setDirection] = useState('asc');
  const [serverRows, setServerRows] = useState(null);
  const [serverTotal, setServerTotal] = useState(0);
  const [serverNote, setServerNote] = useState('');

  const fetchRef = useRef(fetchPage);
  fetchRef.current = fetchPage;

  // Online pagination: ask the backend for just this page.
  useEffect(() => {
    if (!serverMode || !fetchRef.current) {
      setServerRows(null);
      setServerNote('');
      return undefined;
    }
    let cancelled = false;
    const timer = setTimeout(async () => {
      try {
        const res = await fetchRef.current({ page, size, sortBy, direction, search, filters: filterValues });
        if (cancelled) return;
        setServerRows(res.content);
        setServerTotal(res.totalElements);
        setServerNote('');
      } catch (e) {
        if (cancelled) return;
        // Defensive fallback: keep the page usable with client-side results.
        setServerRows(null);
        setServerNote('Server pagination unavailable (' + e.message + '); showing client-side results.');
      }
    }, 250);
    return () => { cancelled = true; clearTimeout(timer); };
  }, [serverMode, page, size, sortBy, direction, search, filterValues, refreshKey]);

  // Client-side search/filter/sort (demo mode, or online fallback).
  const filtered = useMemo(() => {
    const rows = items.filter((item) => {
      const matchesSearch = !search || columns.some((c) =>
        String(item[c.key] ?? '').toLowerCase().includes(search.toLowerCase()));
      const matchesFilters = filters.every((f) => {
        const v = filterValues[f.key];
        return !v || v === 'All' || item[f.key] === v;
      });
      return matchesSearch && matchesFilters;
    });
    const dir = direction === 'desc' ? -1 : 1;
    return [...rows].sort((a, b) => {
      const av = a[sortBy];
      const bv = b[sortBy];
      if (typeof av === 'number' && typeof bv === 'number') return (av - bv) * dir;
      return String(av ?? '').localeCompare(String(bv ?? '')) * dir;
    });
  }, [items, search, filterValues, columns, filters, sortBy, direction]);

  const total = serverRows ? serverTotal : filtered.length;
  const totalPages = Math.max(1, Math.ceil(total / size));
  const safePage = Math.min(page, totalPages - 1);
  const visible = serverRows || filtered.slice(safePage * size, safePage * size + size);

  const resetPage = (fn) => (value) => { fn(value); setPage(0); };

  const openNew = () => {
    const blank = {};
    fields.forEach((f) => { blank[f.key] = f.defaultValue ?? ''; });
    setEditing(blank);
    setError('');
  };

  const submit = async (e) => {
    e.preventDefault();
    const required = fields.find((f) => f.required && !String(editing[f.key] ?? '').trim());
    if (required) { setError(required.label + ' is required'); return; }
    try {
      await onSave(editing);
      setEditing(null);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <section data-testid={testIdPrefix + '-page'}>
      <div className="section-head">
        <div>
          <h2>{title}</h2>
          <p className="subtitle">{subtitle}</p>
        </div>
        <button className="btn primary" data-testid={'add-' + testIdPrefix + '-btn'} onClick={openNew}>
          {addLabel}
        </button>
      </div>

      {!canDelete && (
        <p className="hint role-hint" data-testid="delete-restricted-hint">
          Delete is restricted to Admin / QA Lead roles (enforced in the UI and by the backend API).
        </p>
      )}
      {serverNote && <p className="hint">{serverNote}</p>}

      <div className="toolbar">
        <input className="search" data-testid={testIdPrefix + '-search'} placeholder={'Search ' + title.toLowerCase() + '...'}
               value={search} onChange={(e) => resetPage(setSearch)(e.target.value)} />
        {filters.map((f) => (
          <select key={f.key} data-testid={testIdPrefix + '-filter-' + f.key}
                  value={filterValues[f.key] || 'All'}
                  onChange={(e) => { setFilterValues({ ...filterValues, [f.key]: e.target.value }); setPage(0); }}>
            <option value="All">All {f.label}</option>
            {f.options.map((o) => <option key={o} value={o}>{o}</option>)}
          </select>
        ))}
        <label className="toolbar-label">
          Sort by
          <select data-testid={testIdPrefix + '-sort'} value={sortBy}
                  onChange={(e) => { setSortBy(e.target.value); setPage(0); }}>
            {columns.map((c) => <option key={c.key} value={c.key}>{c.label}</option>)}
          </select>
        </label>
        <button type="button" className="btn secondary" data-testid={testIdPrefix + '-sort-direction'}
                onClick={() => { setDirection(direction === 'asc' ? 'desc' : 'asc'); setPage(0); }}>
          {direction === 'asc' ? '↑ Asc' : '↓ Desc'}
        </button>
        <span className="count" data-testid={testIdPrefix + '-count'}>{total} record(s)</span>
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>{columns.map((c) => <th key={c.key}>{c.label}</th>)}<th>Actions</th></tr>
          </thead>
          <tbody>
            {visible.map((item) => (
              <tr key={item.id} data-testid={testIdPrefix + '-row'}>
                {columns.map((c) => (
                  <td key={c.key}>
                    {c.badge
                      ? <span className={'badge badge-' + String(item[c.key] ?? '').toLowerCase().replace(/\s+/g, '-')}>{item[c.key] ?? '-'}</span>
                      : (item[c.key] ?? '-')}
                  </td>
                ))}
                <td className="actions">
                  <button className="btn small" data-testid={'edit-' + testIdPrefix + '-btn'}
                          onClick={() => { setEditing({ ...item }); setError(''); }}>Edit</button>
                  {canDelete && (
                    <button className="btn small danger" data-testid={'delete-' + testIdPrefix + '-btn'}
                            onClick={() => {
                              if (window.confirm('Delete this record?')) onDelete(item.id);
                            }}>Delete</button>
                  )}
                </td>
              </tr>
            ))}
            {visible.length === 0 && (
              <tr><td colSpan={columns.length + 1} className="empty">No records found. Try a different search, or add a new record.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      <div className="pagination" data-testid={testIdPrefix + '-pagination'}>
        <label className="toolbar-label">
          Page size
          <select data-testid={testIdPrefix + '-page-size'} value={size}
                  onChange={(e) => { setSize(Number(e.target.value)); setPage(0); }}>
            {[5, 10, 20].map((n) => <option key={n} value={n}>{n}</option>)}
          </select>
        </label>
        <button type="button" className="btn secondary" data-testid={testIdPrefix + '-prev-page'}
                disabled={safePage <= 0} onClick={() => setPage(Math.max(0, safePage - 1))}>
          ← Prev
        </button>
        <span className="count" data-testid={testIdPrefix + '-page-info'}>
          Page {safePage + 1} of {totalPages}
        </span>
        <button type="button" className="btn secondary" data-testid={testIdPrefix + '-next-page'}
                disabled={safePage >= totalPages - 1} onClick={() => setPage(Math.min(totalPages - 1, safePage + 1))}>
          Next →
        </button>
      </div>

      {editing && (
        <div className="modal-backdrop" onClick={() => setEditing(null)}>
          <form className="modal" data-testid={testIdPrefix + '-form'} onClick={(e) => e.stopPropagation()} onSubmit={submit}>
            <h3>{editing.id ? 'Edit' : 'Add'} - {title}</h3>
            {error && <p className="error" data-testid="form-error">{error}</p>}
            {fields.map((f) => (
              <label key={f.key} className="field">
                <span>{f.label}{f.required ? ' *' : ''}</span>
                {f.type === 'select' ? (
                  <select data-testid={'field-' + f.key} value={editing[f.key] ?? ''}
                          onChange={(e) => setEditing({ ...editing, [f.key]: e.target.value })}>
                    {f.options.map((o) => (
                      <option key={String(o.value)} value={o.value}>{o.label}</option>
                    ))}
                  </select>
                ) : f.type === 'textarea' ? (
                  <textarea data-testid={'field-' + f.key} rows="4" value={editing[f.key] ?? ''}
                            onChange={(e) => setEditing({ ...editing, [f.key]: e.target.value })} />
                ) : (
                  <input data-testid={'field-' + f.key} value={editing[f.key] ?? ''}
                         onChange={(e) => setEditing({ ...editing, [f.key]: e.target.value })} />
                )}
              </label>
            ))}
            <div className="modal-actions">
              <button type="button" className="btn secondary" onClick={() => setEditing(null)}>Cancel</button>
              <button type="submit" className="btn primary" data-testid={'save-' + testIdPrefix + '-btn'}>Save</button>
            </div>
          </form>
        </div>
      )}
    </section>
  );
}
