import { NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const SIDEBAR_LINKS = [
  { to: '/dashboard', label: 'Dashboard' },
  { to: '/resumes', label: 'Resumes' },
  { to: '/roles', label: 'Mock Interview' },
  { to: '/skill-gaps', label: 'Skill Gap' },
  { to: '/history', label: 'History' },
  { to: '/profile', label: 'Profile' },
];

export default function AppLayout({ children }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  function handleSignOut() {
    logout();
    navigate('/login');
  }

  return (
    <div className="app-shell">
      <aside className="app-sidebar" aria-label="Workspace navigation">
        <NavLink to="/" className="brand sidebar-brand">
          VoiceView AI
        </NavLink>

        <nav className="sidebar-nav">
          {SIDEBAR_LINKS.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
            >
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <div className="sidebar-user">
            <strong className="sidebar-user-name">{user?.fullName || 'Account'}</strong>
            <span className="sidebar-user-email">{user?.email}</span>
          </div>
          <button type="button" className="btn-secondary full-width" onClick={handleSignOut}>
            Sign Out
          </button>
        </div>
      </aside>

      <main className="app-content">{children}</main>
    </div>
  );
}
