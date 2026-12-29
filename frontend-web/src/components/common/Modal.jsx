// Bright Ideas — Composant React (Modal) du domaine common.
import { useRef } from 'react';
import { X } from 'lucide-react';
import { useDialog } from '../../hooks/useDialog';
import { useTranslation } from 'react-i18next';

// Fonction / Composant Modal.
export default function Modal({ title, onClose, children }) {
  const { t } = useTranslation();
  const ref = useRef(null);
  useDialog(ref, onClose);

  return (
    <div className="modal">
      <div className="backdrop" onClick={onClose} />
      <div ref={ref} className="modal__panel modal__panel--form" role="dialog" aria-modal="true" aria-label={t(title)} tabIndex={-1}>
        <button type="button" className="icon-button modal__close" onClick={onClose} aria-label="Close">
          <X size={18} aria-hidden="true" />
        </button>
        <h2 className="section-title">{t(title)}</h2>
        {children}
      </div>
    </div>
  );
}
