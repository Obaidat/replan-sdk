// "Notification Preferences" section. None of these three toggles have a
// corresponding field anywhere in the documented API — kept as
// session-only UI state (not persisted), matching their shown initial
// values, rather than inventing a backend field for them.
import ProfileSectionCard from './ProfileSectionCard';

function ToggleRow({ title, subtitle, value, onChange }) {
  return (
    <div className="flex items-center justify-between py-3">
      <div>
        <p className="text-sm font-semibold text-text-primary">{title}</p>
        <p className="mt-0.5 text-xs text-text-secondary">{subtitle}</p>
      </div>
      <button
        onClick={() => onChange(!value)}
        className={`relative h-6 w-11 shrink-0 rounded-full transition-colors ${value ? 'bg-accent' : 'bg-border'}`}
      >
        <span
          className={`absolute top-0.5 h-5 w-5 rounded-full bg-white transition-transform ${
            value ? 'translate-x-[22px]' : 'translate-x-0.5'
          }`}
        />
      </button>
    </div>
  );
}

export default function NotificationPreferencesSection({
  newCaseAssigned,
  committeeDecisionNeeded,
  weeklySummary,
  onNewCaseAssignedChange,
  onCommitteeDecisionNeededChange,
  onWeeklySummaryChange,
}) {
  return (
    <ProfileSectionCard title="NOTIFICATION PREFERENCES">
      <div className="divide-y divide-divider">
        <ToggleRow
          title="New case assigned"
          subtitle="Get notified when a case is routed to you"
          value={newCaseAssigned}
          onChange={onNewCaseAssignedChange}
        />
        <ToggleRow
          title="Committee decision needed"
          subtitle="Get notified when a case awaits committee review"
          value={committeeDecisionNeeded}
          onChange={onCommitteeDecisionNeededChange}
        />
        <ToggleRow
          title="Weekly summary email"
          subtitle="A digest of decisions and open cases"
          value={weeklySummary}
          onChange={onWeeklySummaryChange}
        />
      </div>
    </ProfileSectionCard>
  );
}
