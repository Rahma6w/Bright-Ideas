// Bright Ideas — Module principal Web (main) de l'application Bright Ideas.
import './i18n';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import App from './App';
import ThemeToggle from './components/common/ThemeToggle';
import './styles/variables.css';
import './styles/global.css';
import './styles/layout.css';
import './styles/feed.css';
import './styles/idea.css';
import './styles/overlays.css';
import './styles/forms.css';
import './styles/auth.css';
import './styles/profile.css';
import './styles/credits.css';
import './styles/messages.css';
import './styles/dark.css';
import './styles/reporting.css';
import './styles/reputation.css';
import './styles/staff.css';
import './styles/team.css';
import './styles/mural.css';

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
    <ThemeToggle />
  </StrictMode>,
);
