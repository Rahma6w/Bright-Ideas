import { Plus } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { SHARE_ROUTE } from '../../config/navigation';

export default function ShareIdeaButton({ className = '' }) {
  const { navigate, requireSignIn } = useApp();

  return (
    <button
      type="button"
      className={`button button--primary ${className}`}
      onClick={() => requireSignIn('share an idea') && navigate(SHARE_ROUTE)}
      aria-label="Share an idea"
    >
      <Plus size={14} strokeWidth={3} aria-hidden="true" />
      <span className="button__label">Share an idea</span>
    </button>
  );
}
