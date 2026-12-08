import { Link } from 'react-router-dom';

/**
 * Red error box. "error" is the object from getErrorInfo() or a plain string.
 * For 401 (session expired) it also shows a link to the login page.
 */
function ErrorMessage({ error }) {
  if (!error) {
    return null;
  }
  const message = typeof error === 'string' ? error : error.message;
  const status = typeof error === 'string' ? null : error.status;

  return (
    <div className="alert alert-error" role="alert">
      <strong>{status ? `Error ${status}: ` : 'Error: '}</strong>
      {message}
      {status === 401 && (
        <div className="alert-action">
          <Link to="/login">Go to login</Link>
        </div>
      )}
    </div>
  );
}

export default ErrorMessage;
