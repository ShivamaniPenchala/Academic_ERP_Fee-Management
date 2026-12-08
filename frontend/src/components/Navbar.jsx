import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

// Top bar: menu button (mobile), user name, role badge and logout
function Navbar({ onMenuClick }) {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  async function handleLogout() {
    await logout();
    navigate('/login?logout=true');
  }

  return (
    <header className="navbar">
      <button className="menu-button" onClick={onMenuClick} aria-label="Open menu">
        ☰
      </button>
      <div className="navbar-title">Student Fee Management</div>
      <div className="navbar-user">
        <div className="navbar-user-text">
          <div className="navbar-name">{user.fullName}</div>
          <div className="navbar-email">{user.email}</div>
        </div>
        <span className={'role-badge role-' + user.role.toLowerCase()}>{user.role}</span>
        <button className="btn btn-light" onClick={handleLogout}>
          Logout
        </button>
      </div>
    </header>
  );
}

export default Navbar;
