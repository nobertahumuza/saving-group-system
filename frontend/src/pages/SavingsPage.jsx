import React from 'react';
import { api, fmtMoney } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { StatusBadge } from './DashboardPage';

export default function SavingsPage() {
  const { user } = useAuth();
  const roles = user?.roles || [];
  const isOfficial = roles.some(r => ['ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY'].includes(r));
  const isTreasurer = roles.includes('TREASURER') || roles.includes('ADMINISTRATOR');
  const isMember = roles.includes('MEMBER');

  const [rows, setRows] = React.useState([]);
  const [myMember, setMyMember] = React.useState(null);
  const [error, setError] = React.useState('');
  const [loading, setLoading] = React.useState(true);
  const [form, setForm] = React.useState({ slotId:'', contributionMonth: new Date().toISOString().slice(0,7)+'-01', paidAmount:'', paymentMethod:'Mobile Money', notes:'' });
  const [proofFile, setProofFile] = React.useState(null);
  const [submitting, setSubmitting] = React.useState(false);

  const load = async () => {
    setLoading(true); setError('');
    try {
      if (isOfficial) {
        const res = await api('/savings');
        setRows(res.data || []);
      } else {
        const [m, s] = await Promise.all([api('/members/me'), api('/savings/my')]);
        setMyMember(m.data);
        setRows(s.data || []);
        if (m.data?.slots?.[0]) setForm(f => ({ ...f, slotId: f.slotId || String(m.data.slots[0].id) }));
      }
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  React.useEffect(() => { load(); }, []);

  const submit = async (e) => {
    e.preventDefault(); setSubmitting(true); setError('');
    try {
      const res = await api('/savings/submit', { method:'POST', body: JSON.stringify({
        slotId: Number(form.slotId),
        contributionMonth: form.contributionMonth,
        paidAmount: Number(form.paidAmount),
        paymentMethod: form.paymentMethod,
        notes: form.notes
      })});
      const paymentId = res.data?.id;
      if (proofFile && paymentId) {
        const fd = new FormData();
        fd.append('file', proofFile);
        await api(`/savings/${paymentId}/proof`, { method:'POST', body: fd });
      }
      setForm(f => ({ ...f, paidAmount:'', notes:'' }));
      setProofFile(null);
      await load();
    } catch (e) { setError(e.message); }
    finally { setSubmitting(false); }
  };

  const verify = async (id, approve) => {
    const note = approve ? '' : (prompt('Reason for rejection (optional):') || '');
    try {
      await api(`/savings/${id}/verify`, { method:'POST', body: JSON.stringify({ approve, note }) });
      await load();
    } catch (e) { setError(e.message); }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-3xl">Savings</h1>
        <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Monthly contributions per slot (window: 15th–18th). Verified payments update balances.</p>
      </div>
      {error && <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

      {isMember && myMember && (
        <form onSubmit={submit} className="card p-5 space-y-4">
          <h2 className="font-semibold">Submit monthly savings</h2>
          <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
            <div>
              <label className="label">Slot</label>
              <select className="input" value={form.slotId} onChange={e=>setForm({...form, slotId:e.target.value})} required>
                <option value="">Select slot</option>
                {myMember.slots?.filter(s=>s.active).map(s => <option key={s.id} value={s.id}>Slot #{s.slotNumber} ({fmtMoney(s.monthlyAmount)})</option>)}
              </select>
            </div>
            <div><label className="label">Contribution month</label><input className="input" type="date" value={form.contributionMonth} onChange={e=>setForm({...form, contributionMonth:e.target.value})} required /></div>
            <div><label className="label">Amount paid (UGX)</label><input className="input" type="number" min="1" value={form.paidAmount} onChange={e=>setForm({...form, paidAmount:e.target.value})} required /></div>
            <div>
              <label className="label">Payment method</label>
              <select className="input" value={form.paymentMethod} onChange={e=>setForm({...form, paymentMethod:e.target.value})}>
                <option>Mobile Money</option><option>Bank</option><option>Cash</option><option>Other</option>
              </select>
            </div>
            <div><label className="label">Payment evidence (optional)</label><input className="input" type="file" accept=".pdf,image/*" onChange={e=>setProofFile(e.target.files?.[0]||null)} /></div>
            <div><label className="label">Notes</label><input className="input" value={form.notes} onChange={e=>setForm({...form, notes:e.target.value})} placeholder="Reference / note" /></div>
          </div>
          <button className="btn-primary" disabled={submitting}>{submitting ? 'Submitting...' : 'Submit for verification'}</button>
        </form>
      )}

      <div className="card p-5">
        <h2 className="font-semibold mb-3">{isOfficial ? 'All savings payments' : 'My savings history'}</h2>
        <div className="table-wrap">
          <table>
            <thead><tr>{isOfficial && <th>Member</th>}<th>Month</th><th>Slot</th><th>Expected</th><th>Paid</th><th>Status</th><th>Reference</th>{isTreasurer && <th>Action</th>}</tr></thead>
            <tbody>
              {loading && <tr><td colSpan="8" className="py-4 text-[#6a7f82]">Loading...</td></tr>}
              {!loading && rows.map(r => (
                <tr key={r.id}>
                  {isOfficial && <td><div className="font-medium">{r.memberName}</div><div className="text-xs text-[#6a7f82]">{r.membershipNumber}</div></td>}
                  <td>{r.contributionMonth}</td>
                  <td>#{r.slotNumber}</td>
                  <td>{fmtMoney(r.expectedAmount)}</td>
                  <td>{fmtMoney(r.paidAmount)}</td>
                  <td><StatusBadge status={r.status} /></td>
                  <td className="font-mono text-xs">{r.reference}</td>
                  {isTreasurer && <td>
                    {r.status === 'PENDING_VERIFICATION' ? (
                      <div className="flex gap-2">
                        <button className="text-green-700 hover:underline text-sm" onClick={()=>verify(r.id,true)}>Verify</button>
                        <button className="text-red-700 hover:underline text-sm" onClick={()=>verify(r.id,false)}>Reject</button>
                      </div>
                    ) : <span className="text-xs text-[#6a7f82]">-</span>}
                  </td>}
                </tr>
              ))}
              {!loading && rows.length===0 && <tr><td colSpan="8" className="py-4 text-[#6a7f82]">No savings records found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
