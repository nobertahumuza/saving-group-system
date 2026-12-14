import React from 'react';
import { api, fmtMoney, fmtDate } from '../api/client';
import { useAuth } from '../context/AuthContext';

export default function MembersPage() {
  const { user } = useAuth();
  const roles = user?.roles || [];
  const canCreate = roles.includes('ADMINISTRATOR') || roles.includes('CHAIRPERSON');
  const [members, setMembers] = React.useState([]);
  const [loading, setLoading] = React.useState(true);
  const [error, setError] = React.useState('');
  const [showForm, setShowForm] = React.useState(false);
  const [form, setForm] = React.useState({ fullName:'', phoneNumber:'', email:'', address:'', numberOfSlots:1, initialPassword:'' });
  const [saving, setSaving] = React.useState(false);

  const load = async () => {
    setLoading(true);
    try { const res = await api('/members'); setMembers(res.data || []); }
    catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  React.useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault(); setSaving(true); setError('');
    try {
      await api('/members', { method:'POST', body: JSON.stringify({ ...form, numberOfSlots: Number(form.numberOfSlots) }) });
      setShowForm(false);
      setForm({ fullName:'', phoneNumber:'', email:'', address:'', numberOfSlots:1, initialPassword:'' });
      await load();
    } catch (err) { setError(err.message); } finally { setSaving(false); }
  };

  const addSlot = async (id) => {
    try { await api(`/members/${id}/slots`, { method:'POST', body: JSON.stringify({}) }); await load(); }
    catch (e) { setError(e.message); }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-start justify-between gap-4 flex-wrap">
        <div>
          <h1 className="font-display text-3xl">Members</h1>
          <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Register members, assign slots, and manage accounts.</p>
        </div>
        {canCreate && <button className="btn-primary" onClick={() => setShowForm(v=>!v)}><i className="fa-solid fa-user-plus"></i>{showForm ? 'Close' : 'Register member'}</button>}
      </div>
      {error && <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

      {showForm && canCreate && (
        <form onSubmit={submit} className="card p-5 grid md:grid-cols-2 gap-4">
          <div><label className="label">Full name</label><input className="input" value={form.fullName} onChange={e=>setForm({...form, fullName:e.target.value})} required /></div>
          <div><label className="label">Phone number</label><input className="input" value={form.phoneNumber} onChange={e=>setForm({...form, phoneNumber:e.target.value})} /></div>
          <div><label className="label">Email (login)</label><input className="input" type="email" value={form.email} onChange={e=>setForm({...form, email:e.target.value})} required /></div>
          <div><label className="label">Address</label><input className="input" value={form.address} onChange={e=>setForm({...form, address:e.target.value})} /></div>
          <div><label className="label">Number of slots</label><input className="input" type="number" min="1" max="20" value={form.numberOfSlots} onChange={e=>setForm({...form, numberOfSlots:e.target.value})} required /></div>
          <div><label className="label">Initial password</label><input className="input" type="password" value={form.initialPassword} onChange={e=>setForm({...form, initialPassword:e.target.value})} required /></div>
          <div className="md:col-span-2 flex gap-3"><button className="btn-primary" disabled={saving}>{saving?'Saving...':'Create member'}</button><button type="button" className="btn-secondary" onClick={()=>setShowForm(false)}>Cancel</button></div>
        </form>
      )}

      <div className="card p-5">
        <div className="flex items-center justify-between mb-3">
          <h2 className="font-semibold">Member directory</h2>
          <span className="text-sm text-[#6a7f82] dark:text-[#9bb0b2]">{members.length} members</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead><tr><th>ID</th><th>Name</th><th>Phone</th><th>Email</th><th>Slots</th><th>Monthly</th><th>Status</th><th>Registered</th>{canCreate && <th>Actions</th>}</tr></thead>
            <tbody>
              {loading && <tr><td colSpan="9" className="py-4 text-[#6a7f82]">Loading...</td></tr>}
              {!loading && members.map(m => (
                <tr key={m.id}>
                  <td className="font-mono text-xs">{m.membershipNumber}</td>
                  <td className="font-medium">{m.fullName}</td>
                  <td>{m.phoneNumber || '-'}</td>
                  <td>{m.email || '-'}</td>
                  <td>{m.slotCount}</td>
                  <td>{fmtMoney(m.totalMonthlyContribution)}</td>
                  <td><span className={`badge ${m.status==='ACTIVE'?'bg-green-100 text-green-800':'bg-gray-100 text-gray-700'}`}>{m.status}</span></td>
                  <td>{fmtDate(m.registrationDate)}</td>
                  {canCreate && <td><button className="text-brand-700 dark:text-[#8fd0d7] text-sm hover:underline" onClick={()=>addSlot(m.id)}>Add slot</button></td>}
                </tr>
              ))}
              {!loading && members.length===0 && <tr><td colSpan="9" className="py-4 text-[#6a7f82]">No members registered yet.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
