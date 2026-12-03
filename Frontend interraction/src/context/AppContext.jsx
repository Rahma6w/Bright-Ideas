import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useReducer,
  useState,
} from 'react';
import { DEFAULT_FILTERS } from '../config/feed';
import { HOME_ROUTE } from '../config/navigation';
import { useAsync } from '../hooks/useAsync';
import { useHashRoute } from '../hooks/useHashRoute';
import { useToasts } from '../hooks/useToasts';
import { getCurrentUser } from '../services/userService';
import { appReducer, initialState } from './appReducer';

const AppContext = createContext(null);

export function AppProvider({ children }) {
  const [state, dispatch] = useReducer(appReducer, initialState);
  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const [commentsIdea, setCommentsIdea] = useState(null);
  const [profileUserId, setProfileUserId] = useState(null);
  const { route, navigate } = useHashRoute(HOME_ROUTE);
  const { toasts, showToast, dismissToast } = useToasts();
  const { data: currentUser } = useAsync(getCurrentUser);

  // Overlays belong to the page they were opened on.
  useEffect(() => {
    setCommentsIdea(null);
    setProfileUserId(null);
  }, [route]);

  const updateFilters = useCallback(
    (changes) => setFilters((previous) => ({ ...previous, ...changes })),
    [],
  );
  const resetFilters = useCallback(
    () => setFilters({ ...DEFAULT_FILTERS, timeRange: 'all' }),
    [],
  );

  const value = useMemo(
    () => ({
      ...state,
      dispatch,
      filters,
      updateFilters,
      resetFilters,
      route,
      navigate,
      currentUser,
      commentsIdea,
      openComments: setCommentsIdea,
      closeComments: () => setCommentsIdea(null),
      profileUserId,
      openProfile: setProfileUserId,
      closeProfile: () => setProfileUserId(null),
      toasts,
      showToast,
      dismissToast,
    }),
    [state, filters, updateFilters, resetFilters, route, navigate, currentUser,
      commentsIdea, profileUserId, toasts, showToast, dismissToast],
  );

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp() {
  const context = useContext(AppContext);
  if (!context) throw new Error('useApp must be used inside <AppProvider>');
  return context;
}
