// Profile & Settings page (docs/design/Profile & Settings Page.png). Owns
// the notification-toggle session state and the edit-dialog visibility;
// everything else is delegated to useProfile/useSaveProfile/usePreferences.
// Mirrors Flutter's features/profile/views/profile_view.dart.
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { AlertCircle, LogOut } from 'lucide-react';
import { useProfile, useSaveProfile } from '../hooks/useProfile';
import { usePreferences } from '../hooks/usePreferences';
import { performLogout } from '../../auth/services/sessionService';
import ProfileSummaryHeader from '../components/ProfileSummaryHeader';
import PersonalInformationSection from '../components/PersonalInformationSection';
import NotificationPreferencesSection from '../components/NotificationPreferencesSection';
import PreferencesSection from '../components/PreferencesSection';
import SecuritySection from '../components/SecuritySection';
import EditProfileDialog from '../components/EditProfileDialog';

export default function ProfilePage() {
  const navigate = useNavigate();
  const { data: employee, isLoading, isError, error, refetch } = useProfile();
  const saveProfile = useSaveProfile();
  const { language, setLanguage, appearance, setAppearance } = usePreferences();

  const [dialogOpen, setDialogOpen] = useState(false);
  const [isLoggingOut, setIsLoggingOut] = useState(false);

  // Session-only notification toggles — no backing field anywhere in the
  // documented API, matching Flutter's ProfileController.
  const [notifyNewCaseAssigned, setNotifyNewCaseAssigned] = useState(true);
  const [notifyCommitteeDecisionNeeded, setNotifyCommitteeDecisionNeeded] = useState(true);
  const [notifyWeeklySummary, setNotifyWeeklySummary] = useState(false);

  const handleLogout = async () => {
    setIsLoggingOut(true);
    await performLogout(navigate);
    setIsLoggingOut(false);
  };

  if (isLoading) {
    return (
      <div className="flex justify-center py-24">
        <span className="h-8 w-8 animate-spin rounded-full border-2 border-border border-t-accent" />
      </div>
    );
  }

  if (isError) {
    return (
      <div className="flex flex-col items-center gap-3 py-24">
        <AlertCircle size={32} className="text-danger" />
        <p className="text-sm text-text-primary">{error?.message ?? 'Something went wrong. Please try again.'}</p>
        <button onClick={refetch} className="rounded-[10px] border border-border px-5 py-2.5 text-sm font-semibold">
          Retry
        </button>
      </div>
    );
  }

  if (!employee) return null;

  return (
    <div className="mx-auto flex w-full max-w-[720px] flex-col items-stretch">
      <h1 className="text-[28px] font-bold leading-tight text-text-primary">Profile & Settings</h1>
      <p className="mt-1 text-sm text-text-secondary">Manage your account, notifications, and security</p>
      <div className="h-6" />

      <ProfileSummaryHeader employee={employee} onEditClick={() => setDialogOpen(true)} />
      <div className="h-6" />
      <PersonalInformationSection employee={employee} />
      <div className="h-5" />
      <NotificationPreferencesSection
        newCaseAssigned={notifyNewCaseAssigned}
        committeeDecisionNeeded={notifyCommitteeDecisionNeeded}
        weeklySummary={notifyWeeklySummary}
        onNewCaseAssignedChange={setNotifyNewCaseAssigned}
        onCommitteeDecisionNeededChange={setNotifyCommitteeDecisionNeeded}
        onWeeklySummaryChange={setNotifyWeeklySummary}
      />
      <div className="h-5" />
      <PreferencesSection
        language={language}
        appearance={appearance}
        onLanguageChange={setLanguage}
        onAppearanceChange={setAppearance}
      />
      <div className="h-5" />
      <SecuritySection />
      <div className="h-6" />
      <button
        onClick={handleLogout}
        disabled={isLoggingOut}
        className="flex items-center gap-1.5 self-start text-sm font-semibold text-danger disabled:opacity-60"
      >
        <LogOut size={18} />
        Log out
      </button>

      {dialogOpen && (
        <EditProfileDialog
          employee={employee}
          isSaving={saveProfile.isPending}
          onSave={async (values) => {
            try {
              await saveProfile.mutateAsync(values);
              return true;
            } catch {
              return false;
            }
          }}
          onClose={() => setDialogOpen(false)}
        />
      )}
    </div>
  );
}
