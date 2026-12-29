// Bright Ideas — Composant React (Presentation) du domaine auth.
import { useTranslation } from 'react-i18next';
// Fonction / Composant Presentation.
export default function Presentation() {
  const { t } = useTranslation();
  return (
    <section className="presentation">
      <p className="presentation__eyebrow">{t('A home for the not-yet')}</p>
      <h1 className="presentation__title">{t('Good ideas get better when they’re shared')}</h1>
      <p className="presentation__subtitle">
        <span>{t('A small spark. A different perspective.')}</span>
        <span>{t('A community that helps you take the next step.')}</span>
      </p>

      <div className="presentation__testimonial">
        <p className="presentation__quote">
          {t('“I came with a sketch. I left with three collaborators and a reason to keep going.”')}
        </p>
        <div className="presentation__author">
          <img src="/assets/images/alex-morgan.png" alt="" width="40" height="40" />
          <div>
            <p>{t('Alex Morgan')}</p>
            <p>{t('Designer & community builder')}</p>
          </div>
        </div>
      </div>

      <p className="presentation__footer">{t('Share freely. Build together. Stay curious.')}</p>
    </section>
  );
}
