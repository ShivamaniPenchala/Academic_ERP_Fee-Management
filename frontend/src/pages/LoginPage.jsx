import { Navigate, useSearchParams } from 'react-router-dom';
import { dashboardPathFor, useAuth } from '../context/AuthContext';
import { GOOGLE_LOGIN_URL } from '../config';
import Loading from '../components/Loading';

// Messages for the ?error=... codes sent by the backend (OAuth2LoginFailureHandler)
const LOGIN_ERRORS = {
  unregistered_user:
    'This Google account is not registered in Academic ERP. Please sign in with your registered email, or contact the accounts office.',
  inactive_user: 'Your account has been deactivated. Please contact the accounts office.',
  profile_missing: 'No student profile is linked to this account. Please contact the accounts office.',
  email_not_verified: 'Your Google email address is not verified.',
  email_missing: 'Google did not share your email address. Please allow email access and try again.',
  access_denied: 'Google sign-in was cancelled.',
  database_unavailable: 'The database is currently unavailable. Please try again later.',
};

function LoginPage() {
  const { user, loading } = useAuth();
  const [searchParams] = useSearchParams();
  const errorCode = searchParams.get('error');
  const loggedOut = searchParams.get('logout');

  if (loading) {
    return <Loading text="Checking your login..." />;
  }
  // Already logged in? Go straight to the dashboard.
  if (user) {
    return <Navigate to={dashboardPathFor(user)} replace />;
  }

  let errorMessage = null;
  if (errorCode) {
    errorMessage = LOGIN_ERRORS[errorCode] || 'Login failed. Please try again.';
  }

  // Login must start on the backend: Spring Security redirects to Google from there.
  function handleGoogleLogin() {
    window.location.href = GOOGLE_LOGIN_URL;
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="login-logo">🎓</div>
        <h1>Academic ERP</h1>
        <p className="login-subtitle">Student Fee Management &middot; Bill History</p>

        {errorMessage && <div className="alert alert-error">{errorMessage}</div>}
        {loggedOut && !errorMessage && <div className="alert alert-success">You have been logged out.</div>}

        <button className="google-button" onClick={handleGoogleLogin}>
          <svg width="20" height="20" viewBox="0 0 48 48" aria-hidden="true">
            <path fill="#FFC107" d="M43.6 20.5H42V20H24v8h11.3C33.7 32.7 29.2 36 24 36c-6.6 0-12-5.4-12-12s5.4-12 12-12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 12.9 4 4 12.9 4 24s8.9 20 20 20 20-8.9 20-20c0-1.3-.1-2.4-.4-3.5z" />
            <path fill="#FF3D00" d="m6.3 14.7 6.6 4.8C14.7 15.1 19 12 24 12c3.1 0 5.8 1.2 7.9 3.1l5.7-5.7C34 6.1 29.3 4 24 4 16.3 4 9.7 8.3 6.3 14.7z" />
            <path fill="#4CAF50" d="M24 44c5.2 0 9.9-2 13.4-5.2l-6.2-5.2C29.2 35.1 26.7 36 24 36c-5.2 0-9.6-3.3-11.3-8l-6.5 5C9.5 39.6 16.2 44 24 44z" />
            <path fill="#1976D2" d="M43.6 20.5H42V20H24v8h11.3c-.8 2.2-2.2 4.2-4.1 5.6l6.2 5.2C37 39.2 44 34 44 24c0-1.3-.1-2.4-.4-3.5z" />
          </svg>
          Login with Google
        </button>

        <p className="login-help">
          Use the Google account registered with the institute. Students and administrators use the same button; your
          role is decided by the system.
        </p>
      </div>
    </div>
  );
}

export default LoginPage;
