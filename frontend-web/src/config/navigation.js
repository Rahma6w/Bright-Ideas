// Bright Ideas — Configuration front-end (navigation) (routes, catégories, constantes).
import {
  Award,
  Bell,
  Bookmark,
  Coins,
  Gift,
  House,
  MessageSquare,
  Settings,
  Shield,
  User,
  Users,
} from 'lucide-react';

export const HOME_ROUTE = 'home';
export const SAVED_ROUTE = 'saved';
export const SHARE_ROUTE = 'share';
export const PROFILE_ROUTE = 'profile';
export const MESSAGES_ROUTE = 'messages';
export const STAFF_ROUTE = 'staff';
export const TEAM_ROUTE = 'team';

/** Routes of the sign-in screens. */
export const AUTH_ROUTES = ['signin', 'register', 'forgot', 'reset-password', 'terms'];

/** Sidebar destinations, in display order. */
export const NAV_ITEMS = [
  { id: HOME_ROUTE, label: 'Home feed', icon: House },
  { id: SAVED_ROUTE, label: 'Saved', icon: Bookmark },
  { id: TEAM_ROUTE, label: 'Team space', icon: Users },
  { id: MESSAGES_ROUTE, label: 'Messages', icon: MessageSquare },
  { id: 'notifications', label: 'Notifications', icon: Bell },
  { id: 'reputation', label: 'Reputation & badges', icon: Award },
  { id: 'profile', label: 'Profile', icon: User },
  { id: 'gift-shop', label: 'Gift shop', icon: Gift },
  { id: 'credits', label: 'Credits', icon: Coins },
  { id: 'settings', label: 'Settings', icon: Settings },
  { id: STAFF_ROUTE, label: 'Staff dashboard', icon: Shield },
];

export const FOOTER_LINKS = [
  { id: 'about', label: 'About' },
  { id: 'guidelines', label: 'Guidelines' },
  { id: 'privacy', label: 'Privacy' },
];

/** Every route that currently renders a placeholder page. */
export const PLACEHOLDER_TITLES = Object.fromEntries(
  [
    ...NAV_ITEMS.filter(({ id }) => ![HOME_ROUTE, SAVED_ROUTE, PROFILE_ROUTE, MESSAGES_ROUTE, STAFF_ROUTE, TEAM_ROUTE].includes(id)),
    ...FOOTER_LINKS,
  ].map(({ id, label }) => [id, label]),
);
