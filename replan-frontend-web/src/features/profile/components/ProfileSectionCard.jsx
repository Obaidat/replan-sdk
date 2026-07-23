// White bordered card with an uppercase section title, reused by every
// section of the Profile page (docs/design/Profile & Settings Page.png).
export default function ProfileSectionCard({ title, children }) {
  return (
    <div className="w-full rounded-xl border border-border bg-surface p-5">
      <h3 className="text-[11px] font-semibold tracking-wide text-text-secondary">{title}</h3>
      <div className="h-3" />
      {children}
    </div>
  );
}
