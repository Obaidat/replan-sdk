// Avatar + dropdown menu (docs/design/Profile & Settings Page.png) shown
// in the top nav of every page. Purely presentational — callers supply
// what each menu item does. Mirrors Flutter's
// lib/shared/widgets/account_menu_button.dart.
import { useEffect, useRef, useState } from 'react';
import { User, Settings, LogOut } from 'lucide-react';

export default function AccountMenuButton({ initials, onProfileTap, onSettingsTap, onLogoutTap }) {
  const [open, setOpen] = useState(false);
  const ref = useRef(null);

  useEffect(() => {
    function onClickOutside(e) {
      if (ref.current && !ref.current.contains(e.target)) setOpen(false);
    }
    document.addEventListener('mousedown', onClickOutside);
    return () => document.removeEventListener('mousedown', onClickOutside);
  }, []);

  const item = (Icon, label, onClick) => (
    <button
      onClick={() => {
        setOpen(false);
        onClick();
      }}
      className="flex w-full items-center gap-2.5 rounded-md px-3 py-2 text-left text-sm text-text-primary hover:bg-neutral-bg"
    >
      <Icon size={18} className="text-text-secondary" />
      {label}
    </button>
  );

  return (
    <div className="relative" ref={ref}>
      <button
        onClick={() => setOpen((v) => !v)}
        className="flex h-8 w-8 items-center justify-center rounded-full bg-neutral-bg text-xs text-text-secondary"
      >
        {initials}
      </button>
      {open && (
        <div className="absolute right-0 top-10 z-20 w-44 rounded-[10px] border border-border bg-surface p-1 shadow-lg">
          {item(User, 'Profile', onProfileTap)}
          {item(Settings, 'Settings', onSettingsTap)}
          {item(LogOut, 'Logout', onLogoutTap)}
        </div>
      )}
    </div>
  );
}
