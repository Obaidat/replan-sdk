// Top navigation bar (docs/design/applications Page.png, History Page.png,
// Profile & Settings Page.png). One shared component reused by every
// authenticated page, parameterized by which tab is active — the Flutter
// source deliberately duplicated this per-feature (CasesTopNav,
// HistoryTopNav, ProfileTopNav) to keep each feature's imports isolated
// under its own migration constraints; React's module boundaries don't
// carry that same cost, so a single reusable component is the better
// "React best practice" fit here per the task brief, and it still keeps
// per-feature files untouched when another feature changes.
import { Check, Bell } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import AccountMenuButton from './AccountMenuButton';
import { ROUTES } from '../constants/routes';
import { performLogout } from '../features/auth/services/sessionService';
import { useAuthStore } from '../store/authStore';

function initialsOf(fullName) {
  const parts = (fullName ?? '').trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) return '';
  if (parts.length === 1) return parts[0].slice(0, 1).toUpperCase();
  return (parts[0].slice(0, 1) + parts[parts.length - 1].slice(0, 1)).toUpperCase();
}

function NavTab({ label, isActive, onClick }) {
  return (
    <button
      onClick={isActive ? undefined : onClick}
      className={`rounded-lg px-3 py-2 text-sm font-semibold transition-colors ${
        isActive ? 'bg-neutral-bg text-text-primary' : 'text-text-secondary hover:text-text-primary'
      }`}
    >
      {label}
    </button>
  );
}

export default function TopNav({ active }) {
  const navigate = useNavigate();
  const employee = useAuthStore((s) => s.employee);
  const initials = initialsOf(employee?.fullName) || 'SM';

  return (
    <div className="flex items-center gap-2 border-b border-divider bg-surface px-6 py-3.5">
      <div className="flex h-7 w-7 items-center justify-center rounded-lg bg-primary">
        <Check size={16} className="text-on-primary" />
      </div>
      <span className="ml-2.5 text-[16px] font-semibold text-text-primary">Loan Restructuring</span>
      <div className="w-8" />
      <NavTab label="Cases" isActive={active === 'cases'} onClick={() => navigate(ROUTES.cases)} />
      <div className="w-2" />
      <NavTab label="History" isActive={active === 'history'} onClick={() => navigate(ROUTES.history)} />
      <div className="flex-1" />
      <Bell size={20} className="text-text-secondary" />
      <div className="w-4" />
      <AccountMenuButton
        initials={initials}
        onProfileTap={() => navigate(ROUTES.profile)}
        onSettingsTap={() => navigate(ROUTES.profile)}
        onLogoutTap={() => performLogout(navigate)}
      />
    </div>
  );
}
