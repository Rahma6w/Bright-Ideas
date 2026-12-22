import { Fragment } from 'react';
import { FOOTER_LINKS } from '../../config/navigation';
import { useTranslation } from 'react-i18next';

export default function PanelFooter() {
  const { t } = useTranslation();
  return (
    <footer className="panel-footer">
      <p>
        {FOOTER_LINKS.map(({ id, label }, index) => (
          <Fragment key={id}>
            {index > 0 && ' · '}
            <a href={`#/${id}`}>{t(label)}</a>
          </Fragment>
        ))}
      </p>
      <p>{t('Support, not investment.')}</p>
      <p>© 2026 nextmatter</p>
    </footer>
  );
}
