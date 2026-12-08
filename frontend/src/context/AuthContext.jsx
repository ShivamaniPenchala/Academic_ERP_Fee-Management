import { createContext, useContext, useEffect, useState } from 'react';
import { getCurrentUser, logoutRequest } from '../api/erpApi';

/**
 * Keeps the logged-in user ({ userId, email, fullName, role }) for the whole app.
 * On start it asks the backend "who am I?" (GET /api/auth/me).
 * The role here is ONLY used to show the right menus; the backend checks every request itself.
 */
const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  async function loadUser() {
    try {
      const response = await getCurrentUser();
      setUser(response.data);
    } catch (error) {
      setUser(null); // 401 = not logged in
    } finally {
      setLoading(false);
    }
  }

  async function logout() {
    try {
      await logoutRequest();
    } catch (error) {
      // Even if the call fails, forget the user on the frontend
    }
    setUser(null);
  }

  useEffect(() => {
    loadUser();
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, logout, reloadUser: loadUser }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}

// Helper: where each role should land after login
export function dashboardPathFor(user) {
  if (user && user.role === 'ADMIN') {
    return '/admin/dashboard';
  }
  return '/student/dashboard';
}
