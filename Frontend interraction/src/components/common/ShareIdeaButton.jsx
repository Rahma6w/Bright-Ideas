import { Plus } from 'lucide-react';
import { useApp } from '../../context/AppContext';

export default function ShareIdeaButton({ className = '' }) {
  const { navigate } = useApp();

  return (
    <button
      type="button"
      className={`button button--primary ${className}`}
      onClick={() => navigate('share')}
      aria-label="Share an idea"
    >
      <Plus size={14} strokeWidth={3} aria-hidden="true" />
      <span className="button__label">Share an idea</span>
    </button>
  );
}
