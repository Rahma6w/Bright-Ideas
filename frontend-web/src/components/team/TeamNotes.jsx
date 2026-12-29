// Bright Ideas — Composant React (TeamNotes) du domaine team.
import { useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../../api';

/** One shared page of notes. It saves by itself a moment after the last key press; the last save wins. */
export default function TeamNotes({ postId, note, noteUpdatedAt, pause, showError }) {
  const { t } = useTranslation();
  const [value, setValue] = useState(note);
  const [state, setState] = useState('saved'); // saved | dirty | saving
  const timer = useRef(null);
  const dirty = useRef(false);

  // Someone else saved: show it, unless this person is in the middle of typing.
  useEffect(() => {
    if (!dirty.current) setValue(note);
  }, [note]);
  useEffect(() => () => clearTimeout(timer.current), []);

  // Gestionnaire save.
  const save = async (text) => {
    setState('saving');
    try {
      await api.saveTeamNote(postId, text);
      dirty.current = false;
      pause.current = false;
      setState('saved');
    } catch (problem) {
      setState('dirty');
      showError(problem);
    }
  };
  // Gestionnaire change.
  const change = (event) => {
    setValue(event.target.value);
    dirty.current = true;
    pause.current = true;
    setState('dirty');
    clearTimeout(timer.current);
    const text = event.target.value;
    timer.current = setTimeout(() => save(text), 800);
  };

  return (
    <section aria-label={t('Notes')}>
      <textarea className="team-notes" value={value} onChange={change} maxLength={20000} rows={16}
        placeholder={t('Write the plan, meeting notes, links… everyone in the team sees this page.')} aria-label={t('Shared notes')} />
      <p className="muted team-hint">
        {state === 'saving' ? t('Saving…') : state === 'dirty' ? t('Unsaved changes') : t('All changes saved')}
        {noteUpdatedAt && state === 'saved' && ` · ${new Date(noteUpdatedAt).toLocaleString()}`}
      </p>
    </section>
  );
}
