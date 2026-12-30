import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Navbar() {
  const { isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();

  function handleLogout() {
    logout();
    navigate('/login');
  }

  return (
    <header className="site-header">
      <div className="container header-inner">
        <Link to="/" className="brand">
          VoiceView AI
        </Link>

        <nav className="nav-links" aria-label="Primary navigation">
          {isAuthenticated ? (
            <>
              <Link to="/dashboard">Dashboard</Link>
              <Link to="/resumes">Resumes</Link>
              <Link to="/roles">Interviews</Link>
              <Link to="/skill-gaps">Skill Gap</Link>
              <Link to="/history">History</Link>
              <Link to="/profile">Profile</Link>
            </>
          ) : (
            <>
              <a href="/#capabilities">Capabilities</a>
              <a href="/#architecture">Architecture</a>
              <a href="/#api-check">API Check</a>
              <Link to="/login">Login</Link>
            </>
          )}
        </nav>

        {isAuthenticated ? (
          <button type="button" className="btn-secondary" onClick={handleLogout}>
            Sign Out
          </button>
        ) : (
          <Link to="/register" className="btn-primary">
            Get Started
          </Link>
        )}
      </div>
    </header>
  );
}
