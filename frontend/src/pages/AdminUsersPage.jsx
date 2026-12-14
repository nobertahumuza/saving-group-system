import React from 'react';
import { api } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function AdminUsersPage() {
  const { user } = useAuth();
  const [users, setUsers] = React.useState([]);
  const [roles, setRoles] = React.useState([]);
  const [error, setError] = React.useState('');
  const [form, setForm] = React.useState({ email:'', fullName:'', phone:'', password:'', roles:['TREASURER'] });
  const isAdmin = (user?.roles || []).includes('ADMINISTRATOR');

  const load = async () => {
    try {
      const [u, r] = await Promise.all([api('/admin/users'), api('/admin/users/roles')]);
      setUsers(u.data || []); setRoles((r.data||[]).map(x=>x.name));
    } catch (e) { setError(e.message); }
  };
  React.useEffect(()=>{ if (isAdmin) load(); }, [isAdmin]);

  const create = async (e) => {
    e.preventDefault(); setError('');
    try {
      await api('/admin/users', { method:'POST', body: JSON.stringify(form) });
      setForm({ email:'', fullName:'', phone:'', password:'', roles:['TREASURER'] });
      await load();
    } catch (e) { setError(e.message); }
  };

  const toggleActive = async (u) => {
    try { await api(`/admin/users/${u.id}/status`, { method:'PATCH', body: JSON.stringify({ active: !u.active }) }); await load(); }
    catch (e) { setError(e.message); }
  };

  if (!isAdmin) return <div className="card p-5">Administrator access required.</div>;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-3xl">Users & Roles</h1>
        <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Manage system users and role assignments.</p>
      </div>
      {error && <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}
      <form onSubmit={create} className="card p-5 grid md:grid-cols-2 gap-4">
        <div><label className="label">Full name</label><input className="input" value={form.fullName} onChange={e=>setForm({...form, fullName:e.target.value})} required /></div>
        <div><label className="label">Email</label><input className="input" type="email" value={form.email} onChange={e=>setForm({...form, email:e.target.value})} required /></div>
        <div><label className="label">Phone</label><input className="input" value={form.phone} onChange={e=>setForm({...form, phone:e.target.value})} /></div>
        <div><label className="label">Temporary password</label><input className="input" type="password" value={form.password} onChange={e=>setForm({...form, password:e.target.value})} required /></div>
        <div className="md:col-span-2">
          <label className="label">Roles</label>
          <div className="flex flex-wrap gap-3">
            {roles.map(r => (
              <label key={r} className="inline-flex items-center gap-2 text-sm">
                <input type="checkbox" checked={form.roles.includes(r)} onChange={e=>{
                  setForm(f => ({...f, roles: e.target.checked ? [...f.roles, r] : f.roles.filter(x=>x!==r)}));
                }} />
                {r}
              </label>
            ))}
          </div>
        </div>
        <div className="md:col-span-2"><button className="btn-primary">Create user</button></div>
      </form>

      <div className="card p-5">
        <h2 className="font-semibold mb-3">System users</h2>
        <div className="table-wrap">
          <table>
            <thead><tr><th>Name</th><th>Email</th><th>Roles</th><th>Active</th><th>Action</th></tr></thead>
            <tbody>
              {users.map(u => (
                <tr key={u.id}>
                  <td className="font-medium">{u.fullName}</td>
                  <td>{u.email}</td>
                  <td>{(u.roles||[]).join(', ')}</td>
                  <td>{u.active ? <span className="badge bg-green-100 text-green-800">Active</span> : <span className="badge bg-gray-100 text-gray-700">Disabled</span>}</td>
                  <td><button className="text-sm text-brand-700 hover:underline" onClick={()=>toggleActive(u)}>{u.active ? 'Disable' : 'Enable'}</button></td>
                </tr>
              ))}
              {users.length===0 && <tr><td colSpan="5" className="py-4 text-[#6a7f82]">No users found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
