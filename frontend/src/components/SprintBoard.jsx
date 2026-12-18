import React, { useMemo, useState } from 'react';
import { seedUsers } from '../services/seedData.js';

// Sprint board: To Do / In Progress / In Review / Done columns with story
// cards. Stories move via ◀ ▶ buttons or HTML5 drag-and-drop; moves call
// PATCH /api/stories/{id}/move online and update local state in demo mode.
export const BOARD_COLUMNS = [
  { status: 'TODO', label: 'To Do' },
  { status: 'IN_PROGRESS', label: 'In Progress' },
  { status: 'IN_REVIEW', label: 'In Review' },
  { status: 'DONE', label: 'Done' }
];

const STORY_TYPES = ['Story', 'Task', 'Bug'];
const PRIORITIES = ['High', 'Medium', 'Low'];

export default function SprintBoard({ stories, sprints, projects, user, canDelete,
                                      onSaveStory, onDeleteStory, onMoveStory, onSaveSprint }) {
  const [sprintFilter, setSprintFilter] = useState('All');
  const [assigneeFilter, setAssigneeFilter] = useState('All');
  const [search, setSearch] = useState('');
  const [editing, setEditing] = useState(null); // story form
  const [sprintForm, setSprintForm] = useState(null); // sprint form
  const [error, setError] = useState('');
  const [dragOver, setDragOver] = useState(null);

  const assignees = useMemo(() => {
    const names = new Set(seedUsers.map((u) => u.name));
    stories.forEach((s) => { if (s.assignee) names.add(s.assignee); });
    if (user && user.name) names.add(user.name);
    return [...names];
  }, [stories, user]);

  const visible = useMemo(() => stories.filter((s) => {
    if (sprintFilter !== 'All' && String(s.sprintId) !== String(sprintFilter)) return false;
    if (assigneeFilter !== 'All' && s.assignee !== assigneeFilter) return false;
    if (search && !(s.title + ' ' + (s.description || '')).toLowerCase().includes(search.toLowerCase())) return false;
    return true;
  }), [stories, sprintFilter, assigneeFilter, search]);

  const selectedSprint = sprints.find((s) => String(s.id) === String(sprintFilter));
  const sprintStories = selectedSprint
    ? stories.filter((s) => String(s.sprintId) === String(selectedSprint.id))
    : stories;
  const totalPoints = sprintStories.reduce((sum, s) => sum + (Number(s.storyPoints) || 0), 0);
  const donePoints = sprintStories
    .filter((s) => s.status === 'DONE')
    .reduce((sum, s) => sum + (Number(s.storyPoints) || 0), 0);
  const progress = totalPoints === 0 ? 0 : Math.round((donePoints * 100) / totalPoints);

  const move = async (story, status) => {
    if (story.status === status) return;
    setError('');
    try {
      await onMoveStory(story, status);
    } catch (err) {
      setError('Could not move story: ' + err.message);
    }
  };

  const moveBy = (story, delta) => {
    const idx = BOARD_COLUMNS.findIndex((c) => c.status === story.status);
    const next = BOARD_COLUMNS[idx + delta];
    if (next) move(story, next.status);
  };

  const openNewStory = () => {
    setEditing({
      title: '', description: '', type: 'Story', storyPoints: 3, priority: 'Medium',
      assignee: user ? user.name : '', status: 'TODO',
      sprintId: selectedSprint ? selectedSprint.id : (sprints[0] ? sprints[0].id : ''),
      projectId: projects[0] ? projects[0].id : ''
    });
    setError('');
  };

  const submitStory = async (e) => {
    e.preventDefault();
    if (!editing.title.trim()) { setError('Story title is required'); return; }
    try {
      await onSaveStory(editing);
      setEditing(null);
    } catch (err) {
      setError(err.message);
    }
  };

  const submitSprint = async (e) => {
    e.preventDefault();
    if (!sprintForm.name.trim()) { setError('Sprint name is required'); return; }
    try {
      const created = await onSaveSprint(sprintForm);
      setSprintForm(null);
      if (created && created.id) setSprintFilter(String(created.id));
    } catch (err) {
      setError(err.message);
    }
  };

  const projectName = (id) => {
    const p = projects.find((x) => String(x.id) === String(id));
    return p ? p.name : null;
  };

  return (
    <section data-testid="board-page">
      <div className="section-head">
        <div>
          <h2>Sprint Board</h2>
          <p className="subtitle">User stories, tasks and bugs across the sprint. Drag cards or use the move buttons.</p>
        </div>
        <div className="head-actions">
          <button className="btn secondary" data-testid="add-sprint-btn"
                  onClick={() => { setSprintForm({ name: '', goal: '', startDate: '', endDate: '', status: 'Planned' }); setError(''); }}>
            + Create Sprint
          </button>
          <button className="btn primary" data-testid="add-story-btn" onClick={openNewStory}>
            + Add Story
          </button>
        </div>
      </div>

      {error && <p className="error" data-testid="board-error">{error}</p>}
      {!canDelete && (
        <p className="hint role-hint">Delete is restricted to Admin / QA Lead roles (enforced in the UI and by the backend API).</p>
      )}

      <div className="toolbar">
        <select data-testid="board-sprint-filter" value={sprintFilter}
                onChange={(e) => setSprintFilter(e.target.value)}>
          <option value="All">All Sprints</option>
          {sprints.map((s) => <option key={s.id} value={s.id}>{s.name} ({s.status})</option>)}
        </select>
        <select data-testid="board-assignee-filter" value={assigneeFilter}
                onChange={(e) => setAssigneeFilter(e.target.value)}>
          <option value="All">All Assignees</option>
          {assignees.map((a) => <option key={a} value={a}>{a}</option>)}
        </select>
        <input className="search" data-testid="board-search" placeholder="Search stories..."
               value={search} onChange={(e) => setSearch(e.target.value)} />
        <span className="count" data-testid="board-count">{visible.length} stor{visible.length === 1 ? 'y' : 'ies'}</span>
      </div>

      <div className="panel sprint-summary" data-testid="sprint-summary">
        <div className="sprint-summary-text">
          <b>{selectedSprint ? selectedSprint.name : 'All sprints'}</b>
          {selectedSprint && (
            <span> • {selectedSprint.goal} • {selectedSprint.startDate} → {selectedSprint.endDate} • {selectedSprint.status}</span>
          )}
          <span> • {donePoints}/{totalPoints} story points done ({progress}%)</span>
        </div>
        <div className="bar-track">
          <div className="bar-fill" style={{ width: progress + '%', background: '#22c55e' }} />
        </div>
      </div>

      <div className="board">
        {BOARD_COLUMNS.map((col, colIdx) => {
          const cards = visible.filter((s) => s.status === col.status);
          return (
            <div key={col.status}
                 className={'board-column' + (dragOver === col.status ? ' drag-over' : '')}
                 data-testid={'board-column-' + col.status}
                 onDragOver={(e) => { e.preventDefault(); setDragOver(col.status); }}
                 onDragLeave={() => setDragOver(null)}
                 onDrop={(e) => {
                   e.preventDefault();
                   setDragOver(null);
                   const id = e.dataTransfer.getData('text/plain');
                   const story = stories.find((s) => String(s.id) === String(id));
                   if (story) move(story, col.status);
                 }}>
              <h3 className="board-column-head">
                {col.label} <span className="badge" data-testid={'board-count-' + col.status}>{cards.length}</span>
              </h3>
              {cards.map((story) => (
                <article key={story.id} className="story-card" data-testid="story-card"
                         draggable
                         onDragStart={(e) => e.dataTransfer.setData('text/plain', String(story.id))}>
                  <p className="story-title">{story.title}</p>
                  <div className="story-meta">
                    <span className={'badge badge-' + String(story.type).toLowerCase()}>{story.type}</span>
                    <span className={'badge badge-' + String(story.priority).toLowerCase()}>{story.priority}</span>
                    <span className="badge points">{story.storyPoints} pts</span>
                  </div>
                  <p className="story-assignee">
                    {story.assignee || 'Unassigned'}
                    {projectName(story.projectId) ? ' • ' + projectName(story.projectId) : ''}
                  </p>
                  <div className="story-actions">
                    <button type="button" className="btn small" data-testid={'move-left-' + story.id}
                            disabled={colIdx === 0} title="Move to previous column"
                            onClick={() => moveBy(story, -1)}>◀</button>
                    <button type="button" className="btn small" data-testid={'move-right-' + story.id}
                            disabled={colIdx === BOARD_COLUMNS.length - 1} title="Move to next column"
                            onClick={() => moveBy(story, 1)}>▶</button>
                    <button type="button" className="btn small" data-testid={'edit-story-' + story.id}
                            onClick={() => { setEditing({ ...story }); setError(''); }}>Edit</button>
                    {canDelete && (
                      <button type="button" className="btn small danger" data-testid={'delete-story-' + story.id}
                              onClick={() => {
                                if (window.confirm('Delete this story?')) onDeleteStory(story.id);
                              }}>Delete</button>
                    )}
                  </div>
                </article>
              ))}
              {cards.length === 0 && <p className="board-empty">No stories here. Drag a card in.</p>}
            </div>
          );
        })}
      </div>

      {editing && (
        <div className="modal-backdrop" onClick={() => setEditing(null)}>
          <form className="modal" data-testid="story-form" onClick={(e) => e.stopPropagation()} onSubmit={submitStory}>
            <h3>{editing.id ? 'Edit' : 'Add'} Story</h3>
            {error && <p className="error">{error}</p>}
            <label className="field"><span>Title *</span>
              <input data-testid="field-story-title" value={editing.title}
                     onChange={(e) => setEditing({ ...editing, title: e.target.value })} />
            </label>
            <label className="field"><span>Description</span>
              <textarea data-testid="field-story-description" rows="3" value={editing.description || ''}
                        onChange={(e) => setEditing({ ...editing, description: e.target.value })} />
            </label>
            <label className="field"><span>Type</span>
              <select data-testid="field-story-type" value={editing.type}
                      onChange={(e) => setEditing({ ...editing, type: e.target.value })}>
                {STORY_TYPES.map((t) => <option key={t} value={t}>{t}</option>)}
              </select>
            </label>
            <label className="field"><span>Story Points</span>
              <input data-testid="field-story-points" type="number" min="0" max="21" value={editing.storyPoints}
                     onChange={(e) => setEditing({ ...editing, storyPoints: e.target.value })} />
            </label>
            <label className="field"><span>Priority</span>
              <select data-testid="field-story-priority" value={editing.priority}
                      onChange={(e) => setEditing({ ...editing, priority: e.target.value })}>
                {PRIORITIES.map((p) => <option key={p} value={p}>{p}</option>)}
              </select>
            </label>
            <label className="field"><span>Assignee</span>
              <select data-testid="field-story-assignee" value={editing.assignee || ''}
                      onChange={(e) => setEditing({ ...editing, assignee: e.target.value })}>
                <option value="">Unassigned</option>
                {assignees.map((a) => <option key={a} value={a}>{a}</option>)}
              </select>
            </label>
            <label className="field"><span>Status</span>
              <select data-testid="field-story-status" value={editing.status}
                      onChange={(e) => setEditing({ ...editing, status: e.target.value })}>
                {BOARD_COLUMNS.map((c) => <option key={c.status} value={c.status}>{c.label}</option>)}
              </select>
            </label>
            <label className="field"><span>Sprint</span>
              <select data-testid="field-story-sprint" value={editing.sprintId ?? ''}
                      onChange={(e) => setEditing({ ...editing, sprintId: e.target.value })}>
                <option value="">No sprint (backlog)</option>
                {sprints.map((s) => <option key={s.id} value={s.id}>{s.name}</option>)}
              </select>
            </label>
            <label className="field"><span>Project</span>
              <select data-testid="field-story-project" value={editing.projectId ?? ''}
                      onChange={(e) => setEditing({ ...editing, projectId: e.target.value })}>
                <option value="">No project</option>
                {projects.map((p) => <option key={p.id} value={p.id}>{p.name}</option>)}
              </select>
            </label>
            <div className="modal-actions">
              <button type="button" className="btn secondary" onClick={() => setEditing(null)}>Cancel</button>
              <button type="submit" className="btn primary" data-testid="save-story-btn">Save Story</button>
            </div>
          </form>
        </div>
      )}

      {sprintForm && (
        <div className="modal-backdrop" onClick={() => setSprintForm(null)}>
          <form className="modal" data-testid="sprint-form" onClick={(e) => e.stopPropagation()} onSubmit={submitSprint}>
            <h3>Create Sprint</h3>
            {error && <p className="error">{error}</p>}
            <label className="field"><span>Sprint Name *</span>
              <input data-testid="field-sprint-name" value={sprintForm.name}
                     onChange={(e) => setSprintForm({ ...sprintForm, name: e.target.value })} />
            </label>
            <label className="field"><span>Goal</span>
              <textarea data-testid="field-sprint-goal" rows="2" value={sprintForm.goal}
                        onChange={(e) => setSprintForm({ ...sprintForm, goal: e.target.value })} />
            </label>
            <label className="field"><span>Start Date</span>
              <input data-testid="field-sprint-start" type="date" value={sprintForm.startDate}
                     onChange={(e) => setSprintForm({ ...sprintForm, startDate: e.target.value })} />
            </label>
            <label className="field"><span>End Date</span>
              <input data-testid="field-sprint-end" type="date" value={sprintForm.endDate}
                     onChange={(e) => setSprintForm({ ...sprintForm, endDate: e.target.value })} />
            </label>
            <label className="field"><span>Status</span>
              <select data-testid="field-sprint-status" value={sprintForm.status}
                      onChange={(e) => setSprintForm({ ...sprintForm, status: e.target.value })}>
                {['Planned', 'Active', 'Completed'].map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </label>
            <div className="modal-actions">
              <button type="button" className="btn secondary" onClick={() => setSprintForm(null)}>Cancel</button>
              <button type="submit" className="btn primary" data-testid="save-sprint-btn">Create Sprint</button>
            </div>
          </form>
        </div>
      )}
    </section>
  );
}
