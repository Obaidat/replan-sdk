// "Security" section. Static display only — no password-change or
// two-factor-authentication endpoints exist, so "Change Password" is not
// wired to any action and the 2FA badge is not interactive.
import { ChevronRight } from 'lucide-react';
import ProfileSectionCard from './ProfileSectionCard';

export default function SecuritySection() {
  return (
    <ProfileSectionCard title="SECURITY">
      <div className="divide-y divide-divider">
        <div className="flex items-center justify-between py-3">
          <div>
            <p className="text-sm font-semibold text-text-primary">Password</p>
            <p className="mt-0.5 text-xs text-text-secondary">Last changed 3 months ago</p>
          </div>
          <div className="flex items-center gap-1 text-sm font-semibold text-text-primary">
            Change Password
            <ChevronRight size={18} className="text-text-muted" />
          </div>
        </div>
        <div className="flex items-center justify-between py-3">
          <div>
            <p className="text-sm font-semibold text-text-primary">Two-factor Authentication</p>
            <p className="mt-0.5 text-xs text-text-secondary">Required for approving cases above JOD 20,000</p>
          </div>
          <span className="rounded-md bg-success-bg px-2.5 py-1 text-xs font-semibold text-success">Enabled</span>
        </div>
      </div>
    </ProfileSectionCard>
  );
}
