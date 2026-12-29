// Bright Ideas — Composant React (Whiteboard) du domaine team.
import { Plus, Trash2 } from 'lucide-react';
import { useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../../api';

export const STICKY_COLORS = ['#fff0ab', '#ffddee', '#dceefa', '#daefd5', '#ffe1cb', '#e9ddfc'];
const BOARD_WIDTH = 1100;
const BOARD_HEIGHT = 560;
const NOTE_WIDTH = 170;

/** A small tilt that never changes for the same note, so the board looks hand-made. */
const tilt = (itemId) => (([...itemId].reduce((sum, ch) => sum + ch.charCodeAt(0), 0) % 5) - 2) * 0.8;

/** Sticky notes the whole team can add, drag around, edit and throw away. */
export default function Whiteboard({ postId, items, setItems, pause, showError }) {
  const { t } = useTranslation();
  const [text, setText] = useState('');
  const [color, setColor] = useState(STICKY_COLORS[0]);
  const [editingId, setEditingId] = useState(null);
  const drag = useRef(null);
  const notes = items.filter((item) => item.kind === 'STICKY');

  const replace = (updated) => setItems((list) => list.map((item) => (item.itemId === updated.itemId ? updated : item)));

  // Gestionnaire add.
  const add = async (event) => {
    event.preventDefault();
    if (!text.trim()) return;
    const x = 20 + (notes.length % 5) * 200;
    const y = 20 + (Math.floor(notes.length / 5) % 3) * 160;
    try {
      const created = await api.addTeamItem(postId, { kind: 'STICKY', text: text.trim(), color, x, y });
      setItems((list) => [...list, created]);
      setText('');
    } catch (problem) {
      showError(problem);
    }
  };

  // Gestionnaire startDrag.
  const startDrag = (event, note) => {
    if (editingId === note.itemId || event.target.closest('button, textarea')) return;
    event.currentTarget.setPointerCapture(event.pointerId);
    drag.current = { id: note.itemId, dx: event.clientX - note.x, dy: event.clientY - note.y };
    pause.current = true;
  };
  // Gestionnaire moveDrag.
  const moveDrag = (event) => {
    const current = drag.current;
    if (!current) return;
    const x = Math.max(0, Math.min(BOARD_WIDTH - NOTE_WIDTH, event.clientX - current.dx));
    const y = Math.max(0, Math.min(BOARD_HEIGHT - 90, event.clientY - current.dy));
    setItems((list) => list.map((item) => (item.itemId === current.id ? { ...item, x: Math.round(x), y: Math.round(y) } : item)));
  };
  // Gestionnaire endDrag.
  const endDrag = async () => {
    const current = drag.current;
    drag.current = null;
    if (!current) return;
    const moved = items.find((item) => item.itemId === current.id);
    try {
      if (moved) await api.editTeamItem(postId, moved.itemId, { x: moved.x, y: moved.y });
    } catch (problem) {
      showError(problem);
    } finally {
      pause.current = false;
    }
  };

  // Gestionnaire saveText.
  const saveText = async (note, value) => {
    setEditingId(null);
    pause.current = false;
    const clean = value.trim();
    if (!clean || clean === note.text) return;
    try {
      replace(await api.editTeamItem(postId, note.itemId, { text: clean }));
    } catch (problem) {
      showError(problem);
    }
  };
  // Gestionnaire remove.
  const remove = async (note) => {
    try {
      await api.deleteTeamItem(postId, note.itemId);
      setItems((list) => list.filter((item) => item.itemId !== note.itemId));
    } catch (problem) {
      showError(problem);
    }
  };

  return (
    <section aria-label={t('Whiteboard')}>
      <form className="team-add" onSubmit={add}>
        <input className="team-add__input" value={text} maxLength={300} onChange={(event) => setText(event.target.value)}
          placeholder={t('Write an idea on a sticky note…')} aria-label={t('New sticky note')} />
        <span className="team-swatches" role="radiogroup" aria-label={t('Note colour')}>
          {STICKY_COLORS.map((swatch) => (
            <button key={swatch} type="button" role="radio" aria-checked={color === swatch} aria-label={swatch}
              className={`team-swatch ${color === swatch ? 'is-selected' : ''}`} style={{ background: swatch }} onClick={() => setColor(swatch)} />
          ))}
        </span>
        <button type="submit" className="button button--primary" disabled={!text.trim()}><Plus size={16} aria-hidden="true" /> {t('Add note')}</button>
      </form>
      <div className="team-board-scroll">
        <div className="team-board" style={{ width: BOARD_WIDTH, height: BOARD_HEIGHT }}>
          {notes.length === 0 && <p className="team-board__empty muted">{t('The whiteboard is empty. Add the first sticky note!')}</p>}
          {notes.map((note) => (
            <div key={note.itemId} className="sticky" style={{ left: note.x, top: note.y, width: NOTE_WIDTH, background: note.color || STICKY_COLORS[0], transform: `rotate(${tilt(note.itemId)}deg)` }}
              onPointerDown={(event) => startDrag(event, note)} onPointerMove={moveDrag} onPointerUp={endDrag} onPointerCancel={endDrag}
              onDoubleClick={() => { setEditingId(note.itemId); pause.current = true; }}>
              {editingId === note.itemId ? (
                <textarea className="sticky__edit" autoFocus defaultValue={note.text} maxLength={300} aria-label={t('Edit note')}
                  onBlur={(event) => saveText(note, event.target.value)}
                  onKeyDown={(event) => { if (event.key === 'Escape') { setEditingId(null); pause.current = false; } }} />
              ) : (
                <p className="sticky__text">{note.text}</p>
              )}
              <button type="button" className="sticky__delete" onClick={() => remove(note)} aria-label={t('Delete note')}><Trash2 size={14} aria-hidden="true" /></button>
            </div>
          ))}
        </div>
      </div>
      <p className="muted team-hint">{t('Drag a note to move it. Double-click to edit.')}</p>
    </section>
  );
}
