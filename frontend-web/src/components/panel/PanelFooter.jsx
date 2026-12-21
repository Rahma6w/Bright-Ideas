import { Fragment } from 'react';
import { FOOTER_LINKS } from '../../config/navigation';

export default function PanelFooter() {
  return (
    <footer className="panel-footer">
      <p>
        {FOOTER_LINKS.map(({ id, label }, index) => (
          <Fragment key={id}>
            {index > 0 && ' · '}
            <a href={`#/${id}`}>{label}</a>
          </Fragment>
        ))}
      </p>
      <p>Support, not investment.</p>
      <p>© 2026 nextmatter</p>
    </footer>
  );
}
