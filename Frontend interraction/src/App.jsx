import CommentsDrawer from './components/comments/CommentsDrawer';
import ToastRegion from './components/common/Toast';
import MainLayout from './components/layout/MainLayout';
import ProfilePreview from './components/profile/ProfilePreview';
import { HOME_ROUTE, PLACEHOLDER_TITLES, SAVED_ROUTE } from './config/navigation';
import { AppProvider, useApp } from './context/AppContext';
import HomeFeedPage from './pages/HomeFeedPage';
import PlaceholderPage from './pages/PlaceholderPage';
import SavedIdeasPage from './pages/SavedIdeasPage';

function CurrentPage() {
  const { route } = useApp();
  if (route === HOME_ROUTE) return <HomeFeedPage />;
  if (route === SAVED_ROUTE) return <SavedIdeasPage />;
  return <PlaceholderPage title={PLACEHOLDER_TITLES[route] ?? 'Page not found'} />;
}

export default function App() {
  return (
    <AppProvider>
      <MainLayout>
        <CurrentPage />
      </MainLayout>
      <CommentsDrawer />
      <ProfilePreview />
      <ToastRegion />
    </AppProvider>
  );
}
