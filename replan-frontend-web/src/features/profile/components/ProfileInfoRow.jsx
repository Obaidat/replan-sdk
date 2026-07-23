// A "Label ........ Value" row, reused across Personal Information. All
// values shown here are read-only — see EditProfileDialog for how
// updateProfile() is actually triggered.
export default function ProfileInfoRow({ label, value }) {
  return (
    <div className="flex items-center justify-between py-3">
      <span className="flex-1 text-sm font-semibold text-text-primary">{label}</span>
      <span className="text-sm text-text-secondary">{value}</span>
    </div>
  );
}
