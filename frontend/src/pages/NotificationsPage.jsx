import React from 'react';
import { api } from '../api/client';

export default function NotificationsPage() {
  const [items, setItems] = React.useState([]);
  const [error, setError] = React.useState('');
  const load = async () => {
    try { const res = await api('/notifications'); setItems(res.data || []); }
    catch (e) { setError(e.message); }
  };
  React.useEffect(()=>{ load(); }, []);
  const markRead = async (id) => {
    try { await api(`/notifications/${id}/read`, { method:'POST' }); await load(); } catch (e) { setError(e.message); }
  };
  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-3xl">Notifications</h1>
        <p className="text-[#6a7f82] dark:text-[#9bb0b2]">Reminders, approvals, and group updates.</p>
      </div>
      {error && <div className="p-3 rounded-lg bg-red-50 text-red-700 border border-red-200 text-sm">{error}</div>}
      <div className="card divide-y divide-[#edf2f2] dark:divide-[#223638]">
        {items.map(n => (
          <div key={n.id} className={`p-4 flex items-start justify-between gap-4 ${n.read ? '' : 'bg-[#f7fbfb] dark:bg-[#132022]'}`}>
            <div className="flex gap-3">
              <div className={`mt-0.5 w-8 h-8 rounded-full flex items-center justify-center ${n.read ? 'bg-gray-100 text-gray-500 dark:bg-[#1b2a2c]' : 'bg-brand-100 text-brand-700'}`}>
                <i className="fa-solid fa-bell text-sm"></i>
              </div>
              <div>
                <div className="font-medium">{n.title} {!n.read && <span className="ml-2 text-xs text-brand-700">(new)</span>}</div>
                <div className="text-sm text-[#5f7275] dark:text-[#9bb0b2] mt-0.5">{n.message}</div>
                <div className="text-xs text-[#7a8e90] mt-1">{new Date(n.createdAt).toLocaleString()}</div>
              </div>
            </div>
            {!n.read && <button className="text-sm text-brand-700 hover:underline" onClick={()=>markRead(n.id)}>Mark read</button>}
          </div>
        ))}
        {items.length === 0 && <div className="p-6 text-[#6a7f82]">No notifications.</div>}
      </div>
    </div>
  );
}
