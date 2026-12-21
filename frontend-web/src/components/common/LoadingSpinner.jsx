import { LoaderCircle } from 'lucide-react';

export default function LoadingSpinner({ label = 'Loading…' }) {
  return (
    <div className="spinner" role="status">
      <LoaderCircle className="spinner__icon" size={22} aria-hidden="true" />
      <span>{label}</span>
    </div>
  );
}
