import React from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const navItems = [
  { to: '/', label: 'Dashboard', icon: 'fa-chart-line', roles: ['ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY','MEMBER'] },
  { to: '/members', label: 'Members', icon: 'fa-users', roles: ['ADMINISTRATOR','CHAIRPERSON','SECRETARY','TREASURER'] },
  { to: '/savings', label: 'Savings', icon: 'fa-piggy-bank', roles: ['ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY','MEMBER'] },
  { to: '/loans', label: 'Loans', icon: 'fa-hand-holding-dollar', roles: ['ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY','MEMBER'] },
  { to: '/notifications', label: 'Notifications', icon: 'fa-bell', roles: ['ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY','MEMBER'] },
  { to: '/admin/users', label: 'Users & Roles', icon: 'fa-user-shield', roles: ['ADMINISTRATOR'] },
  { to: '/profile', label: 'My Profile', icon: 'fa-user', roles: ['ADMINISTRATOR','CHAIRPERSON','TREASURER','SECRETARY','MEMBER'] },
];

export default function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [dark, setDark] = React.useState(() => localStorage.getItem('sgms_theme') === 'dark');
  const [open, setOpen] = React.useState(false);

  React.useEffect(() => {
    document.documentElement.classList.toggle('dark', dark);
    localStorage.setItem('sgms_theme', dark ? 'dark' : 'light');
  }, [dark]);

  const roles = user?.roles || [];
  const items = navItems.filter(i => i.roles.some(r => roles.includes(r)));

  const handleLogout = () => { logout(); navigate('/login'); };

  return (
    <div className="min-h-screen bg-[#f6f8f8] dark:bg-[#0f1718] text-[#172425] dark:text-[#edf3f3]">
      <div className="flex">
        <aside className={`fixed inset-y-0 left-0 z-30 w-64 bg-white dark:bg-[#152022] border-r border-[#dbe6e7] dark:border-[#294042] transform transition-transform lg:translate-x-0 ${open ? 'translate-x-0' : '-translate-x-full'}`}>
          <div className="px-5 py-5 border-b border-[#dbe6e7] dark:border-[#294042]">
            <div className="flex items-center gap-3">
              <div className="w-10 h-10 rounded-xl bg-brand-600 text-white flex items-center justify-center">
                <i className="fa-solid fa-people-group"></i>
              </div>
              <div>
                <div className="font-display text-lg leading-tight">SGMS</div>
                <div className="text-xs text-[#6a7f82] dark:text-[#9bb0b2]">Saving Group System</div>
              </div>
            </div>
          </div>
          <nav className="p-3 space-y-1">
            {items.map(item => (
              <NavLink key={item.to} to={item.to} end={item.to === '/'}
                onClick={() => setOpen(false)}
                className={({isActive}) => `flex items-center gap-3 px-3 py-2.5 rounded-lg text-sm font-medium transition ${isActive ? 'bg-brand-600 text-white' : 'text-[#425a5d] dark:text-[#c7d7d8] hover:bg-[#f1f6f6] dark:hover:bg-[#1b2a2c]'}`}>
                <i className={`fa-solid ${item.icon} w-5 text-center`}></i>
                {item.label}
              </NavLink>
            ))}
          </nav>
          <div className="absolute bottom-0 left-0 right-0 p-4 border-t border-[#dbe6e7] dark:border-[#294042]">
            <div className="text-sm font-medium truncate">{user?.fullName}</div>
            <div className="text-xs text-[#6a7f82] dark:text-[#9bb0b2] truncate">{(user?.roles||[]).join(', ')}</div>
          </div>
        </aside>

        {open && <button className="fixed inset-0 bg-black/30 z-20 lg:hidden" onClick={() => setOpen(false)} aria-label="Close menu" />}

        <div className="flex-1 lg:ml-64 min-w-0">
          <header className="sticky top-0 z-10 bg-[#f6f8f8]/90 dark:bg-[#0f1718]/90 backdrop-blur border-b border-[#dbe6e7] dark:border-[#294042]">
            <div className="px-4 sm:px-6 py-3 flex items-center justify-between gap-4">
              <div className="flex items-center gap-3">
                <button className="lg:hidden p-2 rounded-lg hover:bg-[#edf2f2] dark:hover:bg-[#1b2a2c]" onClick={() => setOpen(true)} aria-label="Open menu">
                  <i className="fa-solid fa-bars"></i>
                </button>
                <div className="hidden sm:block text-sm text-[#6a7f82] dark:text-[#9bb0b2]">Professional saving group operations</div>
              </div>
              <div className="flex items-center gap-2">
                <button className="p-2 rounded-lg hover:bg-[#edf2f2] dark:hover:bg-[#1b2a2c]" onClick={() => setDark(d => !d)} title="Toggle theme">
                  <i className={`fa-solid ${dark ? 'fa-sun' : 'fa-moon'}`}></i>
                </button>
                <button className="btn-secondary !py-1.5 !px-3 text-sm" onClick={handleLogout}>
                  <i className="fa-solid fa-right-from-bracket"></i><span className="hidden sm:inline">Logout</span>
                </button>
              </div>
            </div>
          </header>
          <main className="p-4 sm:p-6">
            <Outlet />
          </main>
        </div>
      </div>
    </div>
  );
}
