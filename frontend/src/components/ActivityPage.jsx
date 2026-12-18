import React, { useEffect, useMemo, useState } from 'react';
import { api, unwrapPage } from '../services/api.js';

// Activity / audit feed: who changed what, when. Online it reads
// GET /api/activity (and GET /api/audit?entityType= when a filter is chosen);
// in demo mode local actions append to the feed (see App.jsx appendActivity).
const ENTITY_TYPES = ['All', 'Project', 'TestCase', 'Defect', 'Story', 'Sprint', 'Auth', 'AI'];

export function normaliseEntry(e) {
  return {
    id: e.id,
    entityType: e.entityType || e.entity || 'General',
    entityId: e.entityId ?? null,
    action: e.action || e.event || 'UPDATED',
    actor: e.actor || e.changedBy || e.userName || e.performedBy || e.username || 'System',
    details: e.details || e.description || e.message || '',
    createdAt: e.createdAt || e.timestamp || e.time || null
  };
}

function formatTime(iso) {
  if (!iso) return '';
  const d = new Date(iso);
  if (Number.isNaN(d.getTime())) return String(iso);
  return d.toLocaleString(undefined, {
    day: '2-digit', month: 'short', hour: '2-digit', minute: '2-digit'
  });
}

export default function ActivityPage({ activity, demoMode, onRefresh }) {
  const [filter, setFilter] = useState('All');
  const [search, setSearch] = useState('');
  const [auditRows, setAuditRows] = useState(null);
  const [note, setNote] = useState('');

  // Online + specific entity type -> query the audit endpoint for that type.
  useEffect(() => {
    if (demoMode || filter === 'All') {
      setAuditRows(null);
      setNote('');
      return undefined;
    }
    let cancelled = false;
    (async () => {
      try {
        const res = await api.audit(filter);
        if (cancelled) return;
        const rows = Array.isArray(res) ? res : unwrapPage(res).content;
        setAuditRows(rows);
        setNote('Showing audit entries for ' + filter + ' from the backend.');
      } catch (e) {
        if (cancelled) return;
        setAuditRows(null);
        setNote('Audit endpoint unavailable; filtering the activity feed locally.');
      }
    })();
    return () => { cancelled = true; };
  }, [demoMode, filter]);

  const entries = useMemo(() => {
    const source = (auditRows || activity).map(normaliseEntry);
    return source
      .filter((e) => filter === 'All' || e.entityType === filter)
      .filter((e) => !search ||
        (e.actor + ' ' + e.action + ' ' + e.details + ' ' + e.entityType)
          .toLowerCase().includes(search.toLowerCase()))
      .sort((a, b) => new Date(b.createdAt || 0) - new Date(a.createdAt || 0));
  }, [activity, auditRows, filter, search]);

  return (
    <section data-testid="activity-page">
      <div className="section-head">
        <div>
          <h2>Activity &amp; Audit Trail</h2>
          <p className="subtitle">
            Who changed what, and when.
            {demoMode ? ' (Demo mode: your local actions are appended here)' : ' (Source: backend activity/audit endpoints)'}
          </p>
        </div>
        {!demoMode && (
          <button className="btn secondary" data-testid="activity-refresh-btn" onClick={onRefresh}>
            Refresh
          </button>
        )}
      </div>

      <div className="toolbar">
        <select data-testid="activity-filter" value={filter} onChange={(e) => setFilter(e.target.value)}>
          {ENTITY_TYPES.map((t) => (
            <option key={t} value={t}>{t === 'All' ? 'All Entity Types' : t}</option>
          ))}
        </select>
        <input className="search" data-testid="activity-search" placeholder="Search activity..."
               value={search} onChange={(e) => setSearch(e.target.value)} />
        <span className="count" data-testid="activity-count">{entries.length} entr{entries.length === 1 ? 'y' : 'ies'}</span>
      </div>
      {note && <p className="hint">{note}</p>}

      <div className="panel">
        {entries.length === 0 && <p className="hint">No activity recorded for this filter yet.</p>}
        <ul className="activity-feed" data-testid="activity-feed">
          {entries.map((e, i) => (
            <li key={String(e.id) + '-' + i} className="activity-entry" data-testid="activity-entry">
              <span className={'badge badge-' + e.entityType.toLowerCase()}>{e.entityType}</span>
              <span className="activity-main">
                <b>{e.actor}</b> {e.action.toLowerCase().replace(/_/g, ' ')}
                {e.entityId != null ? ' #' + e.entityId : ''}
                {e.details ? ' - ' + e.details : ''}
              </span>
              <span className="activity-time">{formatTime(e.createdAt)}</span>
            </li>
          ))}
        </ul>
      </div>
    </section>
  );
}
