import { NavLink } from 'react-router-dom';

const studentLinks = [
  { to: '/student/dashboard', label: 'Dashboard', icon: '🏠' },
  { to: '/student/profile', label: 'My Profile', icon: '👤' },
  { to: '/student/bills/due', label: 'Due Bills', icon: '🧾' },
  { to: '/student/bills/paid', label: 'Paid Bills', icon: '✅' },
];

const adminLinks = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: '🏠' },
  { to: '/admin/students', label: 'Students', icon: '🎓' },
  { to: '/admin/bills/new', label: 'Create Bill', icon: '➕' },
  { to: '/admin/payments', label: 'Payment History', icon: '💳' },
];

// Left menu. Shows different links for ADMIN and STUDENT.
function Sidebar({ role, open, onClose }) {
  const links = role === 'ADMIN' ? adminLinks : studentLinks;

  return (
    <aside className={'sidebar' + (open ? ' sidebar-open' : '')}>
      <div className="sidebar-brand">
        <span className="brand-logo">🎓</span>
        <div>
          <div className="brand-title">Academic ERP</div>
          <div className="brand-subtitle">Fee Management</div>
        </div>
      </div>

      <nav className="sidebar-nav">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            onClick={onClose}
            className={({ isActive }) => 'sidebar-link' + (isActive ? ' active' : '')}
          >
            <span className="sidebar-icon">{link.icon}</span>
            {link.label}
          </NavLink>
        ))}
      </nav>

      <div className="sidebar-footer">{role === 'ADMIN' ? 'Administrator panel' : 'Student portal'}</div>
    </aside>
  );
}

export default Sidebar;
