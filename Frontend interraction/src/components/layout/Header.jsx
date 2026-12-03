import { Menu, User } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { formatNumber } from '../../utils/format';
import ShareIdeaButton from '../common/ShareIdeaButton';
import SearchField from './SearchField';

export default function Header({ isMenuOpen, onOpenMenu }) {
  const { currentUser, navigate } = useApp();

  return (
    <header className="header">
      <div className="header__brand">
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
          onClick={() => navigate('profile')}
          aria-label="Your profile"
        >
          <User className="header__profile-icon" size={18} aria-hidden="true" />
          <span className="header__profile-label">Your profile</span>
        </button>
      </div>
    </header>
  );
}
