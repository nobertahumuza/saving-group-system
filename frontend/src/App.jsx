import React from 'react';
import { Navigate, Route, Routes } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import LoginPage from './pages/LoginPage';
import AppLayout from './layouts/AppLayout';
import DashboardPage from './pages/DashboardPage';
import MembersPage from './pages/MembersPage';
import SavingsPage from './pages/SavingsPage';
import LoansPage from './pages/LoansPage';
import NotificationsPage from './pages/NotificationsPage';
import AdminUsersPage from './pages/AdminUsersPage';
import ProfilePage from './pages/ProfilePage';

function Protected({ children }) {
  const { isAuthed, loading } = useAuth();
  if (loading) return <div className="min-h-screen flex items-center justify-center text-[#567072]">Loading...</div>;
  return isAuthed ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/" element={<Protected><AppLayout /></Protected>}>
        <Route index element={<DashboardPage />} />
        <Route path="members" element={<MembersPage />} />
        <Route path="savings" element={<SavingsPage />} />
        <Route path="loans" element={<LoansPage />} />
        <Route path="notifications" element={<NotificationsPage />} />
        <Route path="admin/users" element={<AdminUsersPage />} />
        <Route path="profile" element={<ProfilePage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
