import React, { createContext, useContext, useEffect, useState } from 'react';
import { api, getToken, getUser, logout as clearAuth, setToken, setUser } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUserState] = useState(getUser());
  const [loading, setLoading] = useState(!!getToken());

  useEffect(() => {
    const token = getToken();
    if (!token) { setLoading(false); return; }
    api('/auth/me').then((res) => {
      const u = res.data;
      setUser(u);
      setUserState(u);
    }).catch(() => {
      clearAuth();
      setUserState(null);
    }).finally(() => setLoading(false));
  }, []);

  const login = async (email, password) => {
    const res = await api('/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) });
    const u = res.data;
    setToken(u.token);
    const stored = { ...u };
    delete stored.token;
    setUser(stored);
    setUserState(stored);
    return stored;
  };

  const logout = () => {
    clearAuth();
    setUserState(null);
  };

  return <AuthContext.Provider value={{ user, loading, login, logout, isAuthed: !!user }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}
