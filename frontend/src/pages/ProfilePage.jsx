import React from 'react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function ProfilePage() {
  const { user } = useAuth();
  const [form, setForm] = React.useState({ currentPassword:'', newPassword:'' });
  const [msg, setMsg] = React.useState('');
  const [error, setError] = React.useState('');

  const submit = async (e) => {
    e.preventDefault(); setMsg(''); setError('');
    try {
      await api('/auth/change-password', { method:'POST', body: JSON.stringify(form) });
      setMsg('Password changed successfully.');
      setForm({ currentPassword:'', newPassword:'' });
    } catch (e) { setError(e.message); }
  };

  return (
    <div className="space-y-6 max-w-3xl">
      <div>
        <h1 className="font-display text-3xl">My Profile</h1>
        <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Account details and security.</p>
      </div>
      <div className="card p-5">
        <h2 className="font-semibold mb-4">Account</h2>
        <div className="grid sm:grid-cols-2 gap-4 text-sm">
          <div><div className="text-[#6a7f82]">Name</div><div className="font-medium">{user?.fullName}</div></div>
          <div><div className="text-[#6a7f82]">Email</div><div className="font-medium">{user?.email}</div></div>
          <div><div className="text-[#6a7f82]">Roles</div><div className="font-medium">{(user?.roles||[]).join(', ')}</div></div>
          <div><div className="text-[#6a7f82]">Member ID</div><div className="font-medium">{user?.memberId || '-'}</div></div>
        </div>
      </div>
      <form onSubmit={submit} className="card p-5 space-y-4">
        <h2 className="font-semibold">Change password</h2>
        {msg && <div className="p-3 rounded-lg bg-green-50 text-green-800 border border-green-200 text-sm">{msg}</div>}
        {error && <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}
        <div><label className="label">Current password</label><input className="input" type="password" value={form.currentPassword} onChange={e=>setForm({...form, currentPassword:e.target.value})} required /></div>
        <div><label className="label">New password</label><input className="input" type="password" value={form.newPassword} onChange={e=>setForm({...form, newPassword:e.target.value})} required minLength={8} /></div>
        <button className="btn-primary">Update password</button>
      </form>
    </div>
  );
}
