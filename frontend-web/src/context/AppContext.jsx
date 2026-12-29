// Bright Ideas — Contexte React (AppContext) gérant l'état global de session et de navigation.
import { createContext, useCallback, useContext, useEffect, useMemo, useRef, useState } from 'react';
import { api, getToken, setToken, SIGNED_OUT_EVENT } from '../api';
import { DEFAULT_FILTERS } from '../config/feed';
import { HOME_ROUTE } from '../config/navigation';
import { useHashRoute } from '../hooks/useHashRoute';
import { usePolling } from '../hooks/usePolling';
import { useMessageStream } from '../hooks/useMessageStream';
import { useToasts } from '../hooks/useToasts';

const AppContext = createContext(null);
const GUEST_KEY = 'brightIdeasGuest';

// Gestionnaire readGuest.
const readGuest = () => {
  try {
    return sessionStorage.getItem(GUEST_KEY) === 'yes';
  } catch {
    return false;
  }
};

// Gestionnaire writeGuest.
const writeGuest = (isGuest) => {
  try {
    if (isGuest) sessionStorage.setItem(GUEST_KEY, 'yes');
    else sessionStorage.removeItem(GUEST_KEY);
  } catch {
    // Storage is blocked: guest mode is simply not remembered.
  }
};

// Fonction / Composant AppProvider.
export function AppProvider({ children }) {
  const [currentUser, setCurrentUser] = useState(null);
  const [isGuest, setIsGuest] = useState(readGuest);
  const [isStarting, setIsStarting] = useState(() => Boolean(getToken()));
  const [startError, setStartError] = useState('');
  // What changed on posts since they were loaded: { [postId]: fields of the post }
  const [postChanges, setPostChanges] = useState({});
  const [savedIds, setSavedIds] = useState([]);
  const [unreadMessages, setUnreadMessages] = useState(0);
  const [unreadNotifications, setUnreadNotifications] = useState(0);
  const [unreadBadges, setUnreadBadges] = useState(0);
  const [filters, setFilters] = useState(DEFAULT_FILTERS);
  const [commentsPost, setCommentsPost] = useState(null);
  const [profileUserId, setProfileUserId] = useState(null);
  const { route, param, query, navigate } = useHashRoute(HOME_ROUTE);
  const { toasts, showToast, dismissToast } = useToasts();
  const userId = currentUser?.userId ?? null;

  const restoreSession = useCallback(() => {
    if (!getToken()) {
      setIsStarting(false);
      return;
    }
    setIsStarting(true);
    setStartError('');
    api.getMe().then(
      (user) => {
        setCurrentUser(user);
        setIsStarting(false);
      },
      (error) => {
        // A rejected token has already been removed; anything else can be retried.
        if (getToken()) setStartError(error.message);
        setIsStarting(false);
      },
    );
  }, []);

  useEffect(restoreSession, [restoreSession]);

  useEffect(() => {
    // Gestionnaire onSignedOut.
    const onSignedOut = () => {
      setCurrentUser(null);
      setSavedIds([]);
      setPostChanges({});
      showToast('Please sign in again');
    };
    window.addEventListener(SIGNED_OUT_EVENT, onSignedOut);
    return () => window.removeEventListener(SIGNED_OUT_EVENT, onSignedOut);
  }, [showToast]);

  useEffect(() => {
    if (!userId) return undefined;
    let cancelled = false;
    api.getSavedPosts().then(
      (posts) => !cancelled && setSavedIds(posts.map((post) => post.postId)),
      () => {},
    );
    return () => {
      cancelled = true;
    };
  }, [userId]);

  /** Asks the server how many messages are waiting; the Messages page calls it after reading. */
  const refreshUnread = useCallback(() => {
    if (!userId) {
      setUnreadMessages(0);
      return;
    }
    api.getUnreadCount().then(({ count }) => setUnreadMessages(count), () => {});
  }, [userId]);

  useEffect(refreshUnread, [refreshUnread]);
  usePolling(refreshUnread, 20000, Boolean(userId));

  /** The bell: how many notifications are unread. The live channel adds to it the moment something happens. */
  const refreshNotifications = useCallback(() => {
    if (!userId) {
      setUnreadNotifications(0);
      setUnreadBadges(0);
      return;
    }
    api.getNotificationCount().then(({ count, badges }) => { setUnreadNotifications(count); setUnreadBadges(badges ?? 0); }, () => {});
  }, [userId]);
  useEffect(refreshNotifications, [refreshNotifications]);
  usePolling(refreshNotifications, 60000, Boolean(userId));
  useMessageStream(null, Boolean(userId), (notification) => {
    setUnreadNotifications((count) => count + 1);
    if (notification.type === 'BADGE') setUnreadBadges((count) => count + 1);
    showToast(`${notification.actorName ? `${notification.actorName} ` : ''}${notification.text}`);
    window.dispatchEvent(new CustomEvent('brightideas:notification', { detail: notification }));
  });
  // Overlays belong to the page they were opened on.
  useEffect(() => {
    setCommentsPost(null);
    setProfileUserId(null);
  }, [route, param]);

  /** Called with the answer of /auth/login or /auth/register. */
  const signIn = useCallback(({ token, user }) => {
    setToken(token);
    writeGuest(false);
    setIsGuest(false);
    setPostChanges({});
    setCurrentUser(user);
    navigate(HOME_ROUTE);
  }, [navigate]);

  const signOut = useCallback(() => {
    setStartError('');
    setToken(null);
    writeGuest(false);
    setIsGuest(false);
    setCurrentUser(null);
    setSavedIds([]);
    setPostChanges({});
    navigate('signin');
  }, [navigate]);

  const enterAsGuest = useCallback(() => {
    writeGuest(true);
    setIsGuest(true);
    navigate(HOME_ROUTE);
  }, [navigate]);

  /** Returns true for members. Guests are sent to the sign-in screen. */
  const requireSignIn = useCallback((reason) => {
    if (userId) return true;
    showToast(`Sign in to ${reason}`);
    navigate('signin');
    return false;
  }, [userId, showToast, navigate]);

  const changePost = useCallback((postId, changes) => {
    setPostChanges((previous) => ({ ...previous, [postId]: { ...previous[postId], ...changes } }));
  }, []);

  const markSaved = useCallback((postId, saved) => {
    setSavedIds((ids) => {
      const others = ids.filter((item) => item !== postId);
      return saved ? [postId, ...others] : others;
    });
    changePost(postId, { saved });
  }, [changePost]);

  const updateFilters = useCallback(
    (changes) => setFilters((previous) => ({ ...previous, ...changes })),
    [],
  );
  const resetFilters = useCallback(
    () => setFilters({ ...DEFAULT_FILTERS, timeRange: 'ALL' }),
    [],
  );

  const value = useMemo(
    () => ({
      currentUser, setCurrentUser, isGuest, isStarting, startError, restoreSession,
      signIn, signOut, enterAsGuest, requireSignIn,
      postChanges, changePost, savedIds, markSaved, unreadMessages, refreshUnread, unreadNotifications, unreadBadges, refreshNotifications,
      filters, updateFilters, resetFilters,
      route, param, query, navigate,
      commentsPost,
      openComments: setCommentsPost,
      closeComments: () => setCommentsPost(null),
      profileUserId,
      openProfile: setProfileUserId,
      closeProfile: () => setProfileUserId(null),
      toasts, showToast, dismissToast,
    }),
    [currentUser, isGuest, isStarting, startError, restoreSession, signIn, signOut, enterAsGuest,
      requireSignIn, postChanges, changePost, savedIds, markSaved, unreadMessages, refreshUnread, unreadNotifications, unreadBadges, refreshNotifications, filters, updateFilters,
      resetFilters, route, param, query, navigate, commentsPost, profileUserId, toasts,
      showToast, dismissToast],
  );

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

// Fonction / Composant useApp.
export function useApp() {
  const context = useContext(AppContext);
  if (!context) throw new Error('useApp must be used inside <AppProvider>');
  return context;
}
