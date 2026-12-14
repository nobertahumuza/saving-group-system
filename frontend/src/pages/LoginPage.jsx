import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function LoginPage() {
  const { login, isAuthed } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = React.useState('');
  const [password, setPassword] = React.useState('');
  const [error, setError] = React.useState('');
  const [loading, setLoading] = React.useState(false);

  React.useEffect(() => { if (isAuthed) navigate('/'); }, [isAuthed, navigate]);

  const onSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      await login(email, password);
      navigate('/');
    } catch (err) {
      setError(err.message || 'Login failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-[#f3f7f7] dark:bg-[#0f1718] flex items-center justify-center p-4">
      <div className="w-full max-w-5xl grid md:grid-cols-2 gap-0 card overflow-hidden shadow-sm">
        <div className="p-8 md:p-10 bg-brand-700 text-white flex flex-col justify-between min-h-[320px]">
          <div>
            <div className="inline-flex items-center gap-3 mb-8">
              <div className="w-12 h-12 rounded-xl bg-white/10 flex items-center justify-center">
                <i className="fa-solid fa-people-group text-xl text-[#f0ddb0]"></i>
              </div>
              <div>
                <div className="font-display text-2xl">SGMS</div>
                <div className="text-sm text-white/75">Saving Group Management System</div>
              </div>
            </div>
            <h1 className="font-display text-3xl md:text-4xl leading-tight mb-4">Manage group savings with clarity and control.</h1>
            <p className="text-white/80 max-w-md">Track member contributions, loans, interest, approvals, and financial records in one secure system.</p>
          </div>
          <div className="mt-8 grid grid-cols-2 gap-4 text-sm text-white/80">
            <div className="flex items-center gap-2"><i className="fa-solid fa-shield-halved text-[#f0ddb0]"></i>Secure access</div>
            <div className="flex items-center gap-2"><i className="fa-solid fa-receipt text-[#f0ddb0]"></i>Audit trail</div>
            <div className="flex items-center gap-2"><i className="fa-solid fa-calculator text-[#f0ddb0]"></i>Accurate totals</div>
            <div className="flex items-center gap-2"><i className="fa-solid fa-mobile-screen text-[#f0ddb0]"></i>Mobile ready</div>
          </div>
        </div>
        <div className="p-8 md:p-10 bg-white dark:bg-[#152022]">
          <h2 className="text-2xl font-semibold mb-1">Sign in</h2>
          <p className="text-sm text-[#6a7f82] dark:text-[#9bb0b2] mb-6">Use your assigned account credentials.</p>
          {error && <div className="mb-4 p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}
          <form onSubmit={onSubmit} className="space-y-4">
            <div>
              <label className="label">Email</label>
              <input className="input" type="email" value={email} onChange={e => setEmail(e.target.value)} placeholder="you@example.com" required />
            </div>
            <div>
              <label className="label">Password</label>
              <input className="input" type="password" value={password} onChange={e => setPassword(e.target.value)} placeholder="Enter password" required />
            </div>
            <button className="btn-primary w-full justify-center" disabled={loading}>
              {loading ? <><i className="fa-solid fa-spinner fa-spin"></i>Signing in...</> : <><i className="fa-solid fa-right-to-bracket"></i>Sign in</>}
            </button>
          </form>
          <div className="mt-6 p-3 rounded-lg bg-[#f6f8f8] dark:bg-[#0f1718] text-xs text-[#6a7f82] dark:text-[#9bb0b2]">
            Default admin (dev): <span className="font-mono">admin@sgms.local</span> / <span className="font-mono">Admin@12345</span>
          </div>
        </div>
      </div>
    </div>
  );
}
