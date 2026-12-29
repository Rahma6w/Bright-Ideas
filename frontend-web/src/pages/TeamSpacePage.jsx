// Bright Ideas — Page React (TeamSpacePage) représentant un écran principal de l'interface Web.
import MuralArt from '../components/common/MuralArt';
import { ArrowLeft, Hammer, MessageSquare } from 'lucide-react';
import { useCallback, useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { api } from '../api';
import Avatar from '../components/common/Avatar';
import EmptyState from '../components/common/EmptyState';
import LoadingSpinner from '../components/common/LoadingSpinner';
import TaskBoard from '../components/team/TaskBoard';
import TeamNotes from '../components/team/TeamNotes';
import Whiteboard from '../components/team/Whiteboard';
import { PROFILE_ROUTE, TEAM_ROUTE } from '../config/navigation';
import { useApp } from '../context/AppContext';

const TABS = [
  { id: 'board', label: 'Whiteboard' },
  { id: 'tasks', label: 'Tasks' },
  { id: 'notes', label: 'Notes' },
];
const REFRESH_MS = 5000;

/** "Team space": the teams the member belongs to, and for each one a whiteboard, a task board and shared notes. */
export default function TeamSpacePage({ postId }) {
  const { t } = useTranslation();
  const { currentUser, navigate } = useApp();
  if (!currentUser) {
    return (
      <div className="page">
        <EmptyState title="Sign in to open your team space" message="Team spaces belong to members." actionLabel="Sign in" onAction={() => navigate('signin')} />
      </div>
    );
  }
  return postId ? <TeamSpace postId={postId} /> : <TeamList />;
}

// Fonction / Composant TeamList.
function TeamList() {
  const { t } = useTranslation();
  const { navigate } = useApp();
  const [teams, setTeams] = useState(null);
  const [error, setError] = useState('');
  useEffect(() => { api.getTeams().then(setTeams, (problem) => setError(problem.message)); }, []);

  return (
    <div className="page">
      <header className="page__header">
        <h1 className="page__title">{t('Team space')}</h1>
        <p className="muted">{t('Build your ideas together: a whiteboard, a task board and shared notes for each team.')}</p>
      </header>
      {error && <p className="field__error" role="alert">{error}</p>}
      {!error && teams === null && <LoadingSpinner />}
      {teams?.length === 0 && (
        <EmptyState title="No team yet" message="Open one of your ideas and choose “Build with a team” to start one." actionLabel="Go to my profile" onAction={() => navigate(PROFILE_ROUTE)} />
      )}
      <ul className="team-list">
        {teams?.map((team) => (
          <li key={team.postId}>
            <button type="button" className="card team-card" onClick={() => navigate(`${TEAM_ROUTE}/${team.postId}`)}>
              <Hammer size={20} aria-hidden="true" />
              <span className="team-card__body">
                <strong>{team.title}</strong>
                <span className="muted">{team.memberCount} {t('members')} · {team.owner ? t('You lead this team') : t('You are a member')}</span>
              </span>
              <span className={`team-status ${team.status === 'REALISED' ? 'is-done' : ''}`}>{team.status === 'REALISED' ? t('Realised') : t('In progress')}</span>
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
}

// Fonction / Composant TeamSpace.
function TeamSpace({ postId }) {
  const { t } = useTranslation();
  const { currentUser, navigate, showToast } = useApp();
  const [space, setSpace] = useState(null);
  const [items, setItems] = useState([]);
  const [note, setNote] = useState({ text: '', at: null });
  const [error, setError] = useState('');
  const [tab, setTab] = useState('board');
  const pause = useRef(false); // true while the member is dragging or typing, so a refresh never overwrites them

  const showError = useCallback((problem) => showToast(problem.message), [showToast]);

  const load = useCallback(async () => {
    try {
      const data = await api.getTeamSpace(postId);
      setSpace(data);
      if (!pause.current) {
        setItems(data.items);
        setNote({ text: data.note, at: data.noteUpdatedAt });
      }
    } catch (problem) {
      setError(problem.status === 404 ? 'This team does not exist, or you are not part of it.' : problem.message);
    }
  }, [postId]);

  useEffect(() => {
    load();
    // Simple "live" updates: ask again every few seconds while the page is visible.
    const timer = setInterval(() => { if (!document.hidden && !pause.current) load(); }, REFRESH_MS);
    return () => clearInterval(timer);
  }, [load]);

  if (error) return <div className="page"><EmptyState title="Team not found" message={error} actionLabel="Back to team space" onAction={() => navigate(TEAM_ROUTE)} /></div>;
  if (!space) return <div className="page"><LoadingSpinner /></div>;

  const done = space.status === 'REALISED';
  // Gestionnaire markRealised.
  const markRealised = async () => {
    try {
      await api.completeRealisation(postId);
      showToast('Marked as realised. Congratulations!');
      load();
    } catch (problem) {
      showError(problem);
    }
  };

  const isLeader = space.ownerId === currentUser.userId;
  // Gestionnaire reopen.
  const reopen = async () => {
    try {
      await api.reopenTeam(postId);
      showToast('Back in progress.');
      load();
    } catch (problem) {
      showError(problem);
    }
  };
  // Gestionnaire deleteSpace.
  const deleteSpace = async () => {
    if (!window.confirm(t('Delete this team space? The whiteboard, tasks and notes are lost. The idea and the team chat stay.'))) return;
    try {
      await api.deleteTeam(postId);
      showToast('Team space deleted.');
      navigate(TEAM_ROUTE);
    } catch (problem) {
      showError(problem);
    }
  };

  return (
    <div className="page team-space">
      <button type="button" className="button button--secondary team-back" onClick={() => navigate(TEAM_ROUTE)}><ArrowLeft size={16} aria-hidden="true" /> {t('All teams')}</button>
      <header className="team-hero">
        <MuralArt />
        <div>
          <p className="team-hero__kicker">{done ? t('Realised') : t('In progress')}</p>
          <h1 className="page__title">{space.title}</h1>
          <ul className="team-members" aria-label={t('Members')}>
            {space.members.map((member) => (
              <li key={member.userId}>
                <button type="button" className="team-member" onClick={() => navigate(`${PROFILE_ROUTE}/${member.userId}`)} title={member.name}>
                  <Avatar user={member} size={30} />
                  <span>{member.name}{member.userId === space.ownerId && ` · ${t('leader')}`}</span>
                </button>
              </li>
            ))}
          </ul>
        </div>
        <div className="team-hero__actions">
          <button type="button" className="button button--secondary" onClick={() => navigate(`messages/${space.conversationId}`)}><MessageSquare size={16} aria-hidden="true" /> {t('Team chat')}</button>
          {!done && isLeader && <button type="button" className="button button--primary" onClick={markRealised}>{t('Mark as realised')}</button>}
          {done && isLeader && <button type="button" className="button button--secondary" onClick={reopen}>{t('Reopen')}</button>}
          {isLeader && <button type="button" className="button button--secondary" onClick={deleteSpace}>{t('Delete team space')}</button>}
        </div>
      </header>

      <div className="team-tabs" role="tablist">
        {TABS.map(({ id, label }) => (
          <button key={id} type="button" role="tab" aria-selected={tab === id} className={`team-tabs__tab ${tab === id ? 'is-active' : ''}`} onClick={() => setTab(id)}>{t(label)}</button>
        ))}
      </div>

      {tab === 'board' && <Whiteboard postId={postId} items={items} setItems={setItems} pause={pause} showError={showError} />}
      {tab === 'tasks' && <TaskBoard postId={postId} items={items} setItems={setItems} members={space.members} showError={showError} />}
      {tab === 'notes' && <TeamNotes postId={postId} note={note.text} noteUpdatedAt={note.at} pause={pause} showError={showError} />}
    </div>
  );
}
