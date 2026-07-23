// Avatar + name + job title/branch + "Change photo"
// (docs/design/Profile & Settings Page.png). "Change photo" is the only
// edit affordance the design provides anywhere on this page, so it's
// reused here as the entry point to the full edit form — see
// EditProfileDialog.
export default function ProfileSummaryHeader({ employee, onEditClick }) {
  const initials = initialsOf(employee.fullName);
  return (
    <div className="flex items-center gap-4">
      <div className="flex h-14 w-14 items-center justify-center rounded-full bg-neutral-bg text-[16px] font-semibold text-text-primary">
        {initials}
      </div>
      <div className="flex-1">
        <p className="text-[16px] font-semibold text-text-primary">{employee.fullName}</p>
        <p className="mt-0.5 text-sm text-text-secondary">
          {employee.jobTitle} · {employee.branch}
        </p>
      </div>
      <button onClick={onEditClick} className="text-sm font-semibold text-accent">
        Change photo
      </button>
    </div>
  );
}

function initialsOf(fullName) {
  const parts = (fullName ?? '').trim().split(/\s+/).filter(Boolean);
  if (parts.length === 0) return '';
  if (parts.length === 1) return parts[0].slice(0, 1).toUpperCase();
  return (parts[0].slice(0, 1) + parts[parts.length - 1].slice(0, 1)).toUpperCase();
}
