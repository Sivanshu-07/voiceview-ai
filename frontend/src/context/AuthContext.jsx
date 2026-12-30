import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import { setAuthToken, setUnauthorizedHandler } from '../services/api';
import {
  getCurrentUser,
  loginUser,
  registerUser,
  updateCurrentUser,
} from '../services/authService';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(null);
  const [user, setUser] = useState(null);

  const clearSession = useCallback(() => {
    setAuthToken(null);
    setToken(null);
    setUser(null);
  }, []);

  useEffect(() => {
    setUnauthorizedHandler(clearSession);
    return () => setUnauthorizedHandler(null);
  }, [clearSession]);

  const applyAuthResponse = useCallback((authResponse) => {
    setAuthToken(authResponse.accessToken);
    setToken(authResponse.accessToken);
    setUser(authResponse.user);
    return authResponse.user;
  }, []);

  const register = useCallback(
    async (payload) => {
      const data = await registerUser(payload);
      return applyAuthResponse(data);
    },
    [applyAuthResponse]
  );

  const login = useCallback(
    async (payload) => {
      const data = await loginUser(payload);
      return applyAuthResponse(data);
    },
    [applyAuthResponse]
  );

  const refreshProfile = useCallback(async () => {
    const profile = await getCurrentUser();
    setUser(profile);
    return profile;
  }, []);

  const updateProfile = useCallback(async (payload) => {
    const updated = await updateCurrentUser(payload);
    setUser(updated);
    return updated;
  }, []);

  const value = useMemo(
    () => ({
      token,
      user,
      isAuthenticated: Boolean(token && user),
      register,
      login,
      logout: clearSession,
      refreshProfile,
      updateProfile,
    }),
    [token, user, register, login, clearSession, refreshProfile, updateProfile]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider.');
  }
  return context;
}
