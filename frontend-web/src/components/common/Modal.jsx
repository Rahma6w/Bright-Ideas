import { useRef } from 'react';
import { X } from 'lucide-react';
import { useDialog } from '../../hooks/useDialog';

export default function Modal({ title, onClose, children }) {
  const ref = useRef(null);
  useDialog(ref, onClose);

  return (
    <div className="modal">
      <div className="backdrop" onClick={onClose} />
      <div ref={ref} className="modal__panel modal__panel--form" role="dialog" aria-modal="true" aria-label={title} tabIndex={-1}>
        <button type="button" className="icon-button modal__close" onClick={onClose} aria-label="Close">
          <X size={18} aria-hidden="true" />
        </button>
        <h2 className="section-title">{title}</h2>
        {children}
      </div>
    </div>
  );
}
