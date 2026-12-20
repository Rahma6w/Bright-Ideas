import { Menu, User } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { formatNumber } from '../../utils/format';
import ShareIdeaButton from '../common/ShareIdeaButton';
import SearchField from './SearchField';
import { PROFILE_ROUTE } from '../../config/navigation';

export default function Header({ isMenuOpen, onOpenMenu, showMenu, className = '' }) {
  const { currentUser, navigate } = useApp();

  return (
    <header className={`header ${className}`}>
      <div className="header__brand">
        {showMenu && (
          <button
            type="button"
            className="icon-button header__menu"
            onClick={onOpenMenu}
            aria-label="Open navigation"
            aria-expanded={isMenuOpen}
            aria-controls="sidebar"
          >
            <Menu size={20} aria-hidden="true" />
          </button>
        )}
        <p className="header__tagline">A home for what comes next.</p>
      </div>

      <SearchField />

      <div className="header__actions">
        <div className="header__group">
          <button type="button" className="header__credits" onClick={() => navigate('credits')}>
            {currentUser ? `${formatNumber(currentUser.credits)} credits` : '— credits'}
          </button>
          <ShareIdeaButton className="header__share" />
        </div>
        <button
          type="button"
          className="header__profile"
          onClick={() => navigate(currentUser ? PROFILE_ROUTE : 'signin')}
          aria-label={currentUser ? 'Your profile' : 'Sign in'}
        >
          <User className="header__profile-icon" size={18} aria-hidden="true" />
          <span className="header__profile-label">{currentUser ? 'Your profile' : 'Sign in'}</span>
        </button>
      </div>
    </header>
  );
}
