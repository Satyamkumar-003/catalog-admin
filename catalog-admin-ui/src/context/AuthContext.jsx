import { createContext, useContext, useState, useCallback, useMemo } from 'react';
import authService from '../services/authService';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => authService.getCurrentUser());
  const [token, setToken] = useState(() => authService.getToken());

  const login = useCallback(async (username, password) => {
    const res = await authService.login(username, password);
    const { token: jwt, username: uname, roles } = res.data.data;
    const userData = { username: uname, roles };
    authService.saveSession(jwt, userData);
    setToken(jwt);
    setUser(userData);
    return userData;
  }, []);

  const logout = useCallback(() => {
    authService.clearSession();
    setToken(null);
    setUser(null);
  }, []);

  const isAuthenticated = Boolean(token);

  const hasRole = useCallback(
    (role) => user?.roles?.includes(role) ?? false,
    [user],
  );

  const isAdmin = useMemo(() => hasRole('ADMIN'), [hasRole]);
  const isViewer = useMemo(
    () => user?.roles?.length === 1 && hasRole('VIEWER'),
    [user, hasRole],
  );
  const canWrite = useMemo(
    () => hasRole('ADMIN') || hasRole('CATALOG_MANAGER'),
    [hasRole],
  );

  const value = useMemo(
    () => ({
      user,
      token,
      login,
      logout,
      isAuthenticated,
      hasRole,
      isAdmin,
      isViewer,
      canWrite,
    }),
    [user, token, login, logout, isAuthenticated, hasRole, isAdmin, isViewer, canWrite],
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
