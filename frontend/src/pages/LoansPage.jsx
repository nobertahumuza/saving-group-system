import React from 'react';
import { api, fmtMoney, fmtDate } from '../api/client';
import { useAuth } from '../context/AuthContext';
import { StatusBadge } from './DashboardPage';

export default function LoansPage() {
  const { user } = useAuth();
  const roles = user?.roles || [];
  const isOfficial = roles.some(r => ['ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY'].includes(r));
  const canApprove = roles.includes('ADMINISTRATOR') || roles.includes('CHAIRPERSON');
  const canDisburse = roles.includes('ADMINISTRATOR') || roles.includes('TREASURER');
  const isMember = roles.includes('MEMBER');
  const [loans, setLoans] = React.useState([]);
  const [error, setError] = React.useState('');
  const [loading, setLoading] = React.useState(true);
  const [form, setForm] = React.useState({ principalAmount:'', purpose:'', repaymentPeriodMonths:3, guarantorNames:'' });
  const [repay, setRepay] = React.useState({ loanId:null, amount:'', paymentMethod:'Mobile Money', reference:'', notes:'' });

  const load = async () => {
    setLoading(true); setError('');
    try {
      const res = await api(isOfficial ? '/loans' : '/loans/my');
      setLoans(res.data || []);
    } catch (e) { setError(e.message); }
    finally { setLoading(false); }
  };
  React.useEffect(()=>{ load(); }, []);

  const apply = async (e) => {
    e.preventDefault(); setError('');
    try {
      await api('/loans/apply', { method:'POST', body: JSON.stringify({
        principalAmount: Number(form.principalAmount),
        purpose: form.purpose,
        repaymentPeriodMonths: Number(form.repaymentPeriodMonths),
        guarantorNames: form.guarantorNames
      })});
      setForm({ principalAmount:'', purpose:'', repaymentPeriodMonths:3, guarantorNames:'' });
      await load();
    } catch (e) { setError(e.message); }
  };

  const review = async (id, action) => {
    try { await api(`/loans/${id}/review`, { method:'POST', body: JSON.stringify({ action }) }); await load(); }
    catch (e) { setError(e.message); }
  };
  const disburse = async (id) => {
    if (!confirm('Disburse this loan? This will record a cash-out transaction.')) return;
    try { await api(`/loans/${id}/disburse`, { method:'POST' }); await load(); }
    catch (e) { setError(e.message); }
  };
  const submitRepay = async (e) => {
    e.preventDefault(); setError('');
    try {
      await api(`/loans/${repay.loanId}/repay`, { method:'POST', body: JSON.stringify({
        amount: Number(repay.amount), paymentMethod: repay.paymentMethod, reference: repay.reference, notes: repay.notes
      })});
      setRepay({ loanId:null, amount:'', paymentMethod:'Mobile Money', reference:'', notes:'' });
      await load();
    } catch (e) { setError(e.message); }
  };

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-3xl">Loans</h1>
        <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Loan applications, approvals, disbursement, and repayments. Interest: 10% per month (simple interest).</p>
      </div>
      {error && <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}

      {isMember && !isOfficial && (
        <form onSubmit={apply} className="card p-5 space-y-4">
          <h2 className="font-semibold">Apply for a loan</h2>
          <div className="grid md:grid-cols-2 gap-4">
            <div><label className="label">Loan amount (UGX)</label><input className="input" type="number" min="1000" value={form.principalAmount} onChange={e=>setForm({...form, principalAmount:e.target.value})} required /></div>
            <div><label className="label">Repayment period (months)</label><input className="input" type="number" min="1" max="60" value={form.repaymentPeriodMonths} onChange={e=>setForm({...form, repaymentPeriodMonths:e.target.value})} required /></div>
            <div><label className="label">Purpose</label><input className="input" value={form.purpose} onChange={e=>setForm({...form, purpose:e.target.value})} required /></div>
            <div><label className="label">Guarantors</label><input className="input" value={form.guarantorNames} onChange={e=>setForm({...form, guarantorNames:e.target.value})} placeholder="Names of guarantors" /></div>
          </div>
          {form.principalAmount && form.repaymentPeriodMonths && (
            <div className="text-sm text-[#5f7275] bg-[#f6f8f8] dark:bg-[#0f1718] p-3 rounded-lg">
              Estimated total interest: <span className="font-semibold">{fmtMoney(Number(form.principalAmount) * 0.10 * Number(form.repaymentPeriodMonths))}</span> | Total payable: <span className="font-semibold">{fmtMoney(Number(form.principalAmount) * (1 + 0.10 * Number(form.repaymentPeriodMonths)))}</span>
            </div>
          )}
          <button className="btn-primary">Submit application</button>
        </form>
      )}

      {repay.loanId && canDisburse && (
        <form onSubmit={submitRepay} className="card p-5 space-y-4 border-brand-500/30">
          <h2 className="font-semibold">Record repayment</h2>
          <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-4">
            <div><label className="label">Amount (UGX)</label><input className="input" type="number" min="1" value={repay.amount} onChange={e=>setRepay({...repay, amount:e.target.value})} required /></div>
            <div><label className="label">Method</label><select className="input" value={repay.paymentMethod} onChange={e=>setRepay({...repay, paymentMethod:e.target.value})}><option>Mobile Money</option><option>Bank</option><option>Cash</option></select></div>
            <div><label className="label">Reference</label><input className="input" value={repay.reference} onChange={e=>setRepay({...repay, reference:e.target.value})} /></div>
            <div><label className="label">Notes</label><input className="input" value={repay.notes} onChange={e=>setRepay({...repay, notes:e.target.value})} /></div>
          </div>
          <div className="flex gap-2"><button className="btn-primary">Record repayment</button><button type="button" className="btn-secondary" onClick={()=>setRepay({loanId:null,amount:'',paymentMethod:'Mobile Money',reference:'',notes:''})}>Cancel</button></div>
        </form>
      )}

      <div className="card p-5">
        <h2 className="font-semibold mb-3">{isOfficial ? 'Loan applications' : 'My loans'}</h2>
        <div className="table-wrap">
          <table>
            <thead><tr>{isOfficial && <th>Member</th>}<th>Loan #</th><th>Principal</th><th>Interest</th><th>Total Payable</th><th>Outstanding</th><th>Status</th><th>Due</th><th>Actions</th></tr></thead>
            <tbody>
              {loading && <tr><td colSpan="9" className="py-4 text-[#6a7f82]">Loading...</td></tr>}
              {!loading && loans.map(l => (
                <tr key={l.id}>
                  {isOfficial && <td><div className="font-medium">{l.memberName}</div><div className="text-xs text-[#6a7f82]">{l.membershipNumber}</div></td>}
                  <td className="font-mono text-xs">{l.loanNumber}</td>
                  <td>{fmtMoney(l.principalAmount)}</td>
                  <td>{fmtMoney(l.totalInterestExpected)}</td>
                  <td>{fmtMoney(l.totalPayable)}</td>
                  <td>{fmtMoney(Number(l.outstandingPrincipal)+Number(l.outstandingInterest))}</td>
                  <td><StatusBadge status={l.status} /></td>
                  <td>{fmtDate(l.dueDate)}</td>
                  <td>
                    <div className="flex gap-2 flex-wrap">
                      {canApprove && (l.status==='SUBMITTED' || l.status==='UNDER_REVIEW') && <>
                        <button className="text-green-700 hover:underline text-sm" onClick={()=>review(l.id,'APPROVE')}>Approve</button>
                        <button className="text-red-700 hover:underline text-sm" onClick={()=>review(l.id,'REJECT')}>Reject</button>
                      </>}
                      {canDisburse && l.status==='APPROVED' && <button className="text-blue-700 hover:underline text-sm" onClick={()=>disburse(l.id)}>Disburse</button>}
                      {canDisburse && l.status==='DISBURSED' && <button className="text-brand-700 hover:underline text-sm" onClick={()=>setRepay(r=>({...r, loanId:l.id}))}>Repay</button>}
                    </div>
                  </td>
                </tr>
              ))}
              {!loading && loans.length===0 && <tr><td colSpan="9" className="py-4 text-[#6a7f82]">No loans found.</td></tr>}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
