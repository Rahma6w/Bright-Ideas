// Bright Ideas — Module principal Web (App) de l'application Bright Ideas.
import CommentsDrawer from './components/comments/CommentsDrawer';
import EmptyState from './components/common/EmptyState';
import LoadingSpinner from './components/common/LoadingSpinner';
import ToastRegion from './components/common/Toast';
import MainLayout from './components/layout/MainLayout';
import ProfilePreview from './components/profile/ProfilePreview';
import {
  AUTH_ROUTES, HOME_ROUTE, MESSAGES_ROUTE, PLACEHOLDER_TITLES, PROFILE_ROUTE, SAVED_ROUTE, SHARE_ROUTE, STAFF_ROUTE, TEAM_ROUTE,
} from './config/navigation';
import { AppProvider, useApp } from './context/AppContext';
import AuthPage from './pages/AuthPage';
import CreditsPage from './pages/CreditsPage';
import GiftShopPage from './pages/GiftShopPage';
import HomeFeedPage from './pages/HomeFeedPage';
import MessagesPage from './pages/MessagesPage';
import PlaceholderPage from './pages/PlaceholderPage';
import ProfilePage from './pages/ProfilePage';
import ReputationPage from './pages/ReputationPage';
import SavedPostsPage from './pages/SavedPostsPage';
import NotificationsPage from './pages/NotificationsPage';
import SettingsPage from './pages/SettingsPage';
import SharePostPage from './pages/SharePostPage';
import StaffDashboardPage from './pages/StaffDashboardPage';
import TeamSpacePage from './pages/TeamSpacePage';

// Fonction / Composant CurrentPage.
function CurrentPage() {
  const { route, param, currentUser, navigate } = useApp();
  // A member who goes "back" to a sign-in screen simply sees the feed.
  if (route === HOME_ROUTE || (currentUser && AUTH_ROUTES.includes(route))) return <HomeFeedPage />;
  if (route === MESSAGES_ROUTE) return <MessagesPage key={currentUser?.userId ?? 'guest'} />;
  if (route === SAVED_ROUTE) return <SavedPostsPage key={currentUser?.userId ?? 'guest'} />;
  if (route === SHARE_ROUTE) return <SharePostPage key={param ?? 'new'} />;
  if (route === 'reputation') return <ReputationPage />;
  if (route === PROFILE_ROUTE) {
    const userId = param ?? currentUser?.userId ?? null;
    return <ProfilePage key={userId ?? 'guest'} userId={userId} />;
  }
  if (route === 'credits') return <CreditsPage />;
  if (route === 'gift-shop') return <GiftShopPage />;
  if (route === 'settings') return <SettingsPage />;
  if (route === TEAM_ROUTE) return <TeamSpacePage key={`${currentUser?.userId ?? 'guest'}-${param ?? 'all'}`} postId={param} />;
  if (route === 'notifications') return <NotificationsPage key={currentUser?.userId ?? 'guest'} />;
  if (route === STAFF_ROUTE) {
    // Staff only: anyone else is turned away and nothing about their session changes.
    if (currentUser?.role !== 'ADMIN') {
      return <EmptyState title="Staff only" message="This page is only for the Bright Ideas staff." actionLabel="Back to home feed" onAction={() => navigate(HOME_ROUTE)} />;
    }
    return <StaffDashboardPage />;
  }
  return <PlaceholderPage title={PLACEHOLDER_TITLES[route] ?? 'Page not found'} />;
}

// Fonction / Composant Screens.
function Screens() {
  const { route, currentUser, isGuest, isStarting, startError, restoreSession, signOut } = useApp();

  if (isStarting) return <LoadingSpinner label="Opening the workshop…" />;
  if (startError) {
    return (
      <div className="start-error">
        <EmptyState
          title="Bright Ideas could not start"
          message={startError}
          actionLabel="Try again"
          onAction={restoreSession}
        />
        <button type="button" className="button button--secondary" onClick={signOut}>
          Sign out
        </button>
      </div>
    );
  }

  // Members and guests use the app; everyone else starts on the sign-in screen.
  const needsAuthScreen = route === 'reset-password' || (!currentUser && (!isGuest || AUTH_ROUTES.includes(route)));
  if (needsAuthScreen) return <AuthPage />;

  return (
    <>
      <MainLayout>
        <CurrentPage />
      </MainLayout>
      <CommentsDrawer />
      <ProfilePreview />
    </>
  );
}

// Fonction / Composant App.
export default function App() {
  return (
    <AppProvider>
      <Screens />
      <ToastRegion />
    </AppProvider>
  );
}
