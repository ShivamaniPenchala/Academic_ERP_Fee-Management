// Address of the Spring Boot backend. Only used for the "Login with Google" link,
// because Google login must start directly on the backend.
// All /api calls go through the Vite proxy (see vite.config.js).
export const BACKEND_URL = import.meta.env.VITE_BACKEND_URL || 'http://localhost:8080';

export const GOOGLE_LOGIN_URL = `${BACKEND_URL}/oauth2/authorization/google`;
