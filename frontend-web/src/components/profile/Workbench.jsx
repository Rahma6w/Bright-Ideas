// Bright Ideas — Composant React (Workbench) du domaine profile.
import { useCallback, useState } from 'react';
import { api, mediaSrc } from '../../api';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import AddProjectModal from './AddProjectModal';
import { useTranslation } from 'react-i18next';

// Fonction / Composant ProjectList.
function ProjectList({ userId, isOwner, onChanged }) {
  const { t } = useTranslation();
  const { showToast } = useApp();
  const load = useCallback(() => api.getUserProjects(userId), [userId]);
  const { data: projects, error, isLoading } = useAsync(load);

  // Gestionnaire remove.
  const remove = async (project) => {
    if (!window.confirm(`Remove “${project.title}” from the workbench?`)) return;
    try {
      await api.deleteProject(project.projectId);
      onChanged();
    } catch (failure) {
      showToast(failure.message);
    }
  };

  if (isLoading) return <p className="muted">{t('Loading the workbench…')}</p>;
  if (error) return <p role="alert">{t('The workbench could not be loaded.')}</p>;
  if (projects.length === 0) return <p className="muted">{t('Nothing on the workbench yet.')}</p>;

  return (
    <ul className="workbench">
      {projects.map((project) => (
        <li key={project.projectId} className={`project ${project.type === 'FIELD_NOTES' ? 'project--notes' : ''}`}>
          {project.imageUrl && <img src={mediaSrc(project.imageUrl)} alt="" loading="lazy" />}
          <div className="project__body">
            {project.fieldNotesLabel && <p className="project__label">{project.fieldNotesLabel}</p>}
            <h3>{project.title}</h3>
            <p>{project.description}</p>
            {project.fileInfo && <p className="muted">{project.fileInfo}</p>}
            {isOwner && (
              <button type="button" className="link-button link-button--danger" onClick={() => remove(project)}>
                Remove
              </button>
            )}
          </div>
        </li>
      ))}
    </ul>
  );
}

// Fonction / Composant Workbench.
export default function Workbench({ userId, isOwner }) {
  const { t } = useTranslation();
  const [isAdding, setIsAdding] = useState(false);
  // A new version reloads the list.
  const [version, setVersion] = useState(0);
  const reload = () => setVersion((value) => value + 1);

  return (
    <section>
      <div className="section-head">
        <h2 className="section-title">{t('On the workbench')}</h2>
        {isOwner && (
          <button type="button" className="button button--secondary" onClick={() => setIsAdding(true)}>
            {t('Add to the workbench')}
          </button>
        )}
      </div>
      <ProjectList key={version} userId={userId} isOwner={isOwner} onChanged={reload} />
      {isAdding && (
        <AddProjectModal
          onClose={() => setIsAdding(false)}
          onSaved={() => {
            setIsAdding(false);
            reload();
          }}
        />
      )}
    </section>
  );
}
