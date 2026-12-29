// Bright Ideas — Composant React (Header) du domaine layout.
import { Bell, Menu, User } from 'lucide-react';
import { useApp } from '../../context/AppContext';
import { formatNumber } from '../../utils/format';
import ShareIdeaButton from '../common/ShareIdeaButton';
import SearchField from './SearchField';
import { PROFILE_ROUTE } from '../../config/navigation';
import LanguageToggle from '../common/LanguageToggle';
import { useTranslation } from 'react-i18next';

// Fonction / Composant Header.
export default function Header({ isMenuOpen, onOpenMenu, showMenu, className = '' }) {
  const { t } = useTranslation();
  const { currentUser, navigate, unreadNotifications } = useApp();

  return (
    <header className={`header ${className}`}>
      <div className="header__brand">
        {showMenu && (
          <button
            type="button"
            className="icon-button header__menu"
            onClick={onOpenMenu}
            aria-label={t('Open navigation')}
            aria-expanded={isMenuOpen}
            aria-controls="sidebar"
          >
            <Menu size={20} aria-hidden="true" />
          </button>
        )}
        <p className="header__tagline">{t('A home for what comes next.')}</p>
      </div>

      <SearchField />

      <div className="header__actions">
        <div className="header__group">
          <button type="button" className="header__credits" onClick={() => navigate('credits')}>
            {currentUser ? `${formatNumber(currentUser.credits)} Sparks` : '— Sparks'}
          </button>
          <ShareIdeaButton className="header__share" />
          <LanguageToggle />
          {currentUser && (
            <button type="button" className="icon-button header__bell" onClick={() => navigate('notifications')} aria-label={t('Notifications')}>
              <Bell size={18} aria-hidden="true" />
              {unreadNotifications > 0 && <span className="header__bell-count">{unreadNotifications > 99 ? '99+' : unreadNotifications}</span>}
            </button>
          )}
        </div>
        <button
          type="button"
          className="header__profile"
          onClick={() => navigate(currentUser ? PROFILE_ROUTE : 'signin')}
          aria-label={currentUser ? t('Your profile') : t('Sign in')}
        >
          <User className="header__profile-icon" size={18} aria-hidden="true" />
          <span className="header__profile-label">{currentUser ? t('Your profile') : t('Sign in')}</span>
        </button>
      </div>
    </header>
  );
}
