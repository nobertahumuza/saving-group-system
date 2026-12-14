import React from 'react';
import { api, fmtMoney } from '../api/client';
import { useAuth } from '../context/AuthContext';

function StatCard({ title, value, icon, sub }) {
  return (
    <div className="card p-4">
      <div className="flex items-start justify-between gap-3">
        <div>
          <div className="text-sm text-[#6a7f82] dark:text-[#9bb0b2]">{title}</div>
          <div className="text-2xl font-semibold mt-1">{value}</div>
          {sub && <div className="text-xs text-[#6a7f82] dark:text-[#9bb0b2] mt-1">{sub}</div>}
        </div>
        <div className="w-10 h-10 rounded-lg bg-[#eef6f6] dark:bg-[#1b2a2c] text-brand-700 dark:text-[#8fd0d7] flex items-center justify-center">
          <i className={`fa-solid ${icon}`}></i>
        </div>
      </div>
    </div>
  );
}

export default function DashboardPage() {
  const { user } = useAuth();
  const roles = user?.roles || [];
  const isMemberOnly = roles.includes('MEMBER') && !roles.some(r => ['ADMINISTRATOR','TREASURER','CHAIRPERSON','SECRETARY'].includes(r));
  const [data, setData] = React.useState(null);
  const [member, setMember] = React.useState(null);
  const [mySavings, setMySavings] = React.useState([]);
  const [myLoans, setMyLoans] = React.useState([]);
  const [error, setError] = React.useState('');

  React.useEffect(() => {
    (async () => {
      try {
        if (isMemberOnly) {
          const [m, s, l] = await Promise.all([api('/members/me'), api('/savings/my'), api('/loans/my')]);
          setMember(m.data); setMySavings(s.data || []); setMyLoans(l.data || []);
        } else {
          const res = await api('/reports/dashboard');
          setData(res.data);
        }
      } catch (e) { setError(e.message); }
    })();
  }, [isMemberOnly]);

  if (error) return <div className="p-4 rounded-lg bg-red-50 text-red-700 border border-red-200">{error}</div>;

  if (isMemberOnly) {
    const totalPaid = mySavings.filter(s => s.status === 'VERIFIED' || s.status === 'PARTIALLY_PAID').reduce((a,b)=>a+Number(b.paidAmount||0),0);
    const loanBalance = myLoans.filter(l => l.status==='DISBURSED' || l.status==='APPROVED').reduce((a,b)=>a+Number(b.outstandingPrincipal||0)+Number(b.outstandingInterest||0),0);
    const interestDue = myLoans.filter(l => l.status==='DISBURSED').reduce((a,b)=>a+Number(b.outstandingInterest||0),0);
    return (
      <div className="space-y-6">
        <div>
          <h1 className="font-display text-3xl">Member Dashboard</h1>
          <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Your savings, loans, and contribution summary.</p>
        </div>
        <div className="grid sm:grid-cols-2 xl:grid-cols-4 gap-4">
          <StatCard title="My Slots" value={member?.slotCount ?? '-'} icon="fa-layer-group" sub={member ? fmtMoney(member.totalMonthlyContribution) + ' / month' : ''} />
          <StatCard title="Verified Savings" value={fmtMoney(totalPaid)} icon="fa-piggy-bank" />
          <StatCard title="Loan Balance" value={fmtMoney(loanBalance)} icon="fa-hand-holding-dollar" />
          <StatCard title="Interest Due" value={fmtMoney(interestDue)} icon="fa-percent" />
        </div>
        <div className="grid lg:grid-cols-2 gap-6">
          <div className="card p-5">
            <h2 className="font-semibold mb-3">Recent Savings</h2>
            <div className="table-wrap">
              <table><thead><tr><th>Month</th><th>Slot</th><th>Expected</th><th>Paid</th><th>Status</th></tr></thead>
                <tbody>
                  {mySavings.slice(0,8).map(s => (
                    <tr key={s.id}><td>{s.contributionMonth}</td><td>#{s.slotNumber}</td><td>{fmtMoney(s.expectedAmount)}</td><td>{fmtMoney(s.paidAmount)}</td><td><StatusBadge status={s.status} /></td></tr>
                  ))}
                  {mySavings.length===0 && <tr><td colSpan="5" className="text-[#6a7f82] py-4">No savings records yet.</td></tr>}
                </tbody>
              </table>
            </div>
          </div>
          <div className="card p-5">
            <h2 className="font-semibold mb-3">My Loans</h2>
            <div className="table-wrap">
              <table><thead><tr><th>Loan</th><th>Principal</th><th>Outstanding</th><th>Status</th></tr></thead>
                <tbody>
                  {myLoans.slice(0,8).map(l => (
                    <tr key={l.id}><td>{l.loanNumber}</td><td>{fmtMoney(l.principalAmount)}</td><td>{fmtMoney(Number(l.outstandingPrincipal)+Number(l.outstandingInterest))}</td><td><StatusBadge status={l.status} /></td></tr>
                  ))}
                  {myLoans.length===0 && <tr><td colSpan="4" className="text-[#6a7f82] py-4">No loan records yet.</td></tr>}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      </div>
    );
  }

  if (!data) return <div className="text-[#6a7f82]">Loading dashboard...</div>;
  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-3xl">Dashboard</h1>
        <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Overview of group operations and finances.</p>
      </div>
      <div className="grid sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <StatCard title="Total Members" value={data.totalMembers} icon="fa-users" />
        <StatCard title="Total Slots" value={data.totalSlots} icon="fa-layer-group" />
        <StatCard title="Expected (This Month)" value={fmtMoney(data.expectedSavingsThisMonth)} icon="fa-calendar" />
        <StatCard title="Verified (This Month)" value={fmtMoney(data.verifiedSavingsThisMonth)} icon="fa-circle-check" />
        <StatCard title="Total Verified Savings" value={fmtMoney(data.totalVerifiedSavings)} icon="fa-piggy-bank" />
        <StatCard title="Outstanding Loans" value={fmtMoney(data.outstandingLoanPrincipal)} icon="fa-hand-holding-dollar" />
        <StatCard title="Outstanding Interest" value={fmtMoney(data.outstandingLoanInterest)} icon="fa-percent" />
        <StatCard title="Group Cash Balance" value={fmtMoney(data.groupCashBalance)} icon="fa-vault" />
      </div>
      <div className="grid sm:grid-cols-2 gap-4">
        <div className="card p-5">
          <div className="text-sm text-[#6a7f82] dark:text-[#9bb0b2]">Pending actions</div>
          <div className="mt-3 space-y-2">
            <div className="flex justify-between"><span>Savings verifications</span><span className="font-semibold">{data.pendingSavingsVerifications}</span></div>
            <div className="flex justify-between"><span>Loan applications (submitted)</span><span className="font-semibold">{data.pendingLoans}</span></div>
          </div>
        </div>
        <div className="card p-5">
          <div className="text-sm text-[#6a7f82] dark:text-[#9bb0b2]">Operating rules</div>
          <ul className="mt-3 space-y-2 text-sm">
            <li><i className="fa-solid fa-circle-check text-brand-600 mr-2"></i>Savings window: 15th–18th of each month.</li>
            <li><i className="fa-solid fa-circle-check text-brand-600 mr-2"></i>Default contribution: UGX 10,000 per slot.</li>
            <li><i className="fa-solid fa-circle-check text-brand-600 mr-2"></i>Loan interest: 10% per month (simple interest).</li>
          </ul>
        </div>
      </div>
    </div>
  );
}

export function StatusBadge({ status }) {
  const map = {
    VERIFIED: 'bg-green-100 text-green-800',
    APPROVED: 'bg-green-100 text-green-800',
    COMPLETED: 'bg-green-100 text-green-800',
    DISBURSED: 'bg-blue-100 text-blue-800',
    PENDING_VERIFICATION: 'bg-amber-100 text-amber-800',
    SUBMITTED: 'bg-amber-100 text-amber-800',
    UNDER_REVIEW: 'bg-amber-100 text-amber-800',
    PARTIALLY_PAID: 'bg-orange-100 text-orange-800',
    PENDING: 'bg-amber-100 text-amber-800',
    UNPAID: 'bg-gray-100 text-gray-700',
    REJECTED: 'bg-red-100 text-red-800',
    EXITED: 'bg-gray-100 text-gray-700',
    ACTIVE: 'bg-green-100 text-green-800',
  };
  return <span className={`badge ${map[status] || 'bg-gray-100 text-gray-700'}`}>{status || '-'}</span>;
}
