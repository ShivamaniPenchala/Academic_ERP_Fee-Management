import { Link, Navigate } from 'react-router-dom';
import { dashboardPathFor, useAuth } from '../context/AuthContext';
import Loading from './Loading';

/**
 * Frontend route guard.
 *  - not logged in        -> go to /login
 *  - logged in, wrong role -> show "Access denied"
 * This only improves the user experience. The REAL protection is on the backend
 * (SecurityConfig), which returns 401/403 for every API call that is not allowed.
 */
function ProtectedRoute({ role, children }) {
  const { user, loading } = useAuth();

  if (loading) {
    return <Loading text="Checking your login..." />;
  }
  if (!user) {
    return <Navigate to="/login" replace />;
  }
  if (user.role !== role) {
    return (
      <div className="center-page">
        <div className="card narrow-card">
          <h2>Access denied (403)</h2>
          <p>
            You are logged in as <strong>{user.role}</strong>. This page is only for <strong>{role}</strong> users.
          </p>
          <Link className="btn btn-primary" to={dashboardPathFor(user)}>
            Go to my dashboard
          </Link>
        </div>
      </div>
    );
  }
  return children;
}

export default ProtectedRoute;
