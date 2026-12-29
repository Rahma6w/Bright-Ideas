// Bright Ideas — Composant React (TaskBoard) du domaine team.
import { ArrowLeft, ArrowRight, Plus, Trash2 } from 'lucide-react';
import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../../api';

const COLUMNS = [
  { id: 'TODO', label: 'To do' },
  { id: 'DOING', label: 'Doing' },
  { id: 'DONE', label: 'Done' },
];

/** A very simple scrum board: three columns, cards move with the arrows or by dragging. */
export default function TaskBoard({ postId, items, setItems, members, showError }) {
  const { t } = useTranslation();
  const [text, setText] = useState('');
  const [dragged, setDragged] = useState(null);
  const tasks = items.filter((item) => item.kind === 'TASK');
  const nameOf = (userId) => members.find((member) => member.userId === userId)?.name ?? '';

  // Gestionnaire add.
  const add = async (event) => {
    event.preventDefault();
    if (!text.trim()) return;
    try {
      const created = await api.addTeamItem(postId, { kind: 'TASK', text: text.trim(), column: 'TODO' });
      setItems((list) => [...list, created]);
      setText('');
    } catch (problem) {
      showError(problem);
    }
  };
  // Gestionnaire move.
  const move = async (task, column) => {
    if (task.column === column) return;
    setItems((list) => list.map((item) => (item.itemId === task.itemId ? { ...item, column } : item)));
    try {
      await api.editTeamItem(postId, task.itemId, { column });
    } catch (problem) {
      setItems((list) => list.map((item) => (item.itemId === task.itemId ? task : item)));
      showError(problem);
    }
  };
  // Gestionnaire remove.
  const remove = async (task) => {
    try {
      await api.deleteTeamItem(postId, task.itemId);
      setItems((list) => list.filter((item) => item.itemId !== task.itemId));
    } catch (problem) {
      showError(problem);
    }
  };

  return (
    <section aria-label={t('Tasks')}>
      <form className="team-add" onSubmit={add}>
        <input className="team-add__input" value={text} maxLength={300} onChange={(event) => setText(event.target.value)}
          placeholder={t('Add a task…')} aria-label={t('New task')} />
        <button type="submit" className="button button--primary" disabled={!text.trim()}><Plus size={16} aria-hidden="true" /> {t('Add task')}</button>
      </form>
      <div className="team-columns">
        {COLUMNS.map((column, index) => {
          const list = tasks.filter((task) => task.column === column.id);
          return (
            <div key={column.id} className={`team-column team-column--${column.id.toLowerCase()}`}
              onDragOver={(event) => event.preventDefault()}
              onDrop={() => { if (dragged) move(dragged, column.id); setDragged(null); }}>
              <h3 className="team-column__title">{t(column.label)} <span className="team-column__count">{list.length}</span></h3>
              {list.length === 0 && <p className="muted team-column__empty">{t('Nothing here')}</p>}
              {list.map((task) => (
                <article key={task.itemId} className="task" draggable onDragStart={() => setDragged(task)} onDragEnd={() => setDragged(null)}>
                  <p className="task__text">{task.text}</p>
                  {nameOf(task.createdBy) && <p className="task__who muted">{nameOf(task.createdBy)}</p>}
                  <div className="task__actions">
                    <button type="button" className="task__button" disabled={index === 0} onClick={() => move(task, COLUMNS[index - 1].id)} aria-label={t('Move left')}><ArrowLeft size={14} aria-hidden="true" /></button>
                    <button type="button" className="task__button" disabled={index === COLUMNS.length - 1} onClick={() => move(task, COLUMNS[index + 1].id)} aria-label={t('Move right')}><ArrowRight size={14} aria-hidden="true" /></button>
                    <button type="button" className="task__button" onClick={() => remove(task)} aria-label={t('Delete task')}><Trash2 size={14} aria-hidden="true" /></button>
                  </div>
                </article>
              ))}
            </div>
          );
        })}
      </div>
    </section>
  );
}
