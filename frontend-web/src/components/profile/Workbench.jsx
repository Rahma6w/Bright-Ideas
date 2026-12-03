import { useCallback, useState } from 'react';
import { api, mediaSrc } from '../../api';
import { useApp } from '../../context/AppContext';
import { useAsync } from '../../hooks/useAsync';
import AddProjectModal from './AddProjectModal';

function ProjectList({ userId, isOwner, onChanged }) {
  const { showToast } = useApp();
  const load = useCallback(() => api.getUserProjects(userId), [userId]);
  const { data: projects, error, isLoading } = useAsync(load);

  const remove = async (project) => {
    if (!window.confirm(`Remove “${project.title}” from the workbench?`)) return;
    try {
      await api.deleteProject(project.projectId);
      onChanged();
    } catch (failure) {
      showToast(failure.message);
    }
  };

  if (isLoading) return <p className="muted">Loading the workbench…</p>;
  if (error) return <p role="alert">The workbench could not be loaded.</p>;
  if (projects.length === 0) return <p className="muted">Nothing on the workbench yet.</p>;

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

export default function Workbench({ userId, isOwner }) {
  const [isAdding, setIsAdding] = useState(false);
  // A new version reloads the list.
  const [version, setVersion] = useState(0);
  const reload = () => setVersion((value) => value + 1);

  return (
    <section>
      <div className="section-head">
        <h2 className="section-title">On the workbench</h2>
        {isOwner && (
          <button type="button" className="button button--secondary" onClick={() => setIsAdding(true)}>
            + Add feature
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
