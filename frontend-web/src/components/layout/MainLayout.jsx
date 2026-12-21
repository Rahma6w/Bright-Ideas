import { useCallback, useEffect, useState } from 'react';
import { STAFF_ROUTE } from '../../config/navigation';
import { useApp } from '../../context/AppContext';
import { useMediaQuery } from '../../hooks/useMediaQuery';
import Header from './Header';
import RightPanel from './RightPanel';
import Sidebar from './Sidebar';

// Keep in sync with the sidebar breakpoint in styles/layout.css.
const COMPACT_QUERY = '(max-width: 1023px)';

export default function MainLayout({ children }) {
  const { route } = useApp();
  const isStaffPage = route === STAFF_ROUTE;
  const isCompact = useMediaQuery(COMPACT_QUERY);
  const [isMenuOpen, setIsMenuOpen] = useState(false);
  const closeMenu = useCallback(() => setIsMenuOpen(false), []);

  useEffect(closeMenu, [route, isCompact, closeMenu]);

  return (
    <>
      <Header isMenuOpen={isMenuOpen} onOpenMenu={() => setIsMenuOpen(true)} />
      <div className={isStaffPage ? 'app-body app-body--wide' : 'app-body'}>
        <Sidebar isOverlay={isCompact} isOpen={isCompact && isMenuOpen} onClose={closeMenu} />
        <main className="app-main">{children}</main>
        {!isStaffPage && <RightPanel />}
      </div>
    </>
  );
}
