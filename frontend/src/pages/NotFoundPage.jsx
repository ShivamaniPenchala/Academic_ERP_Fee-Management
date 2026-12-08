import { Link } from 'react-router-dom';

function NotFoundPage() {
  return (
    <div className="center-page">
      <div className="card narrow-card">
        <h2>Page not found (404)</h2>
        <p>The page you are looking for does not exist.</p>
        <Link className="btn btn-primary" to="/">
          Go home
        </Link>
      </div>
    </div>
  );
}

export default NotFoundPage;
