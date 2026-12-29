// Bright Ideas — Composant React (MainLayout) du domaine layout.
import { useCallback, useEffect, useState } from 'react';
import { STAFF_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useMediaQuery } from '../../hooks/useMediaQuery';
import Header from './Header';
import RightPanel from './RightPanel';
import Sidebar from './Sidebar';

// Keep in sync with the sidebar breakpoint in styles/layout.css.
const COMPACT_QUERY = '(max-width: 1023px)';

// Fonction / Composant MainLayout.
export default function MainLayout({ children }) {
  const { route } = useApp();
  const isStaffPage = route === STAFF_ROUTE;
  const isCompact = useMediaQuery(COMPACT_QUERY);
  const isReputationTabletQuery = useMediaQuery('(min-width: 700px) and (max-width: 1023px)');
  const isReputationTablet = route === 'reputation' && isReputationTabletQuery;
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const closeMenu = useCallback(() => setIsMenuOpen(false), []);

  useEffect(closeMenu, [route, isCompact, isReputationTablet, closeMenu]);

  return (
    <>
      <Header
        isMenuOpen={isMenuOpen}
        onOpenMenu={() => setIsMenuOpen(true)}
        showMenu={isCompact && !isReputationTablet}
        className={isReputationTablet ? 'header--reputation-tablet' : ''}
      />
      <div className={`app-body ${route === 'reputation' ? 'app-body--reputation' : ''} ${isStaffPage ? 'app-body--wide' : ''}`}>
        <Sidebar
          isOverlay={isCompact && !isReputationTablet}
          isOpen={isCompact && !isReputationTablet && isMenuOpen}
          onClose={closeMenu}
        />
        <main className="app-main">{children}</main>
        {!isStaffPage && <RightPanel />}
      </div>
    </>
  );
}
