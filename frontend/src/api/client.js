export const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api';

export function getToken() {
  return localStorage.getItem('sgms_token');
}
export function setToken(token) {
  if (token) localStorage.setItem('sgms_token', token);
  else localStorage.removeItem('sgms_token');
}
export function getUser() {
  const raw = localStorage.getItem('sgms_user');
  return raw ? JSON.parse(raw) : null;
}
export function setUser(user) {
  if (user) localStorage.setItem('sgms_user', JSON.stringify(user));
  else localStorage.removeItem('sgms_user');
}
export function logout() {
  setToken(null);
  setUser(null);
}

export async function api(path, options = {}) {
  const token = getToken();
  const headers = { ...(options.headers || {}) };
  if (!(options.body instanceof FormData)) {
    headers['Content-Type'] = headers['Content-Type'] || 'application/json';
  }
  if (token) headers['Authorization'] = `Bearer ${token}`;
  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const text = await res.text();
  let data;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }
  if (!res.ok) {
    const msg = data?.message || (typeof data === 'string' ? data : 'Request failed');
    throw new Error(msg);
  }
  return data;
}

export function fmtMoney(amount) {
  const n = Number(amount || 0);
  return 'UGX ' + n.toLocaleString('en-UG');
}
export function fmtDate(d) {
  if (!d) return '-';
  return new Date(d).toLocaleDateString();
}
