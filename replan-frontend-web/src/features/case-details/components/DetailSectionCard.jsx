// White bordered card with a title, reused by every section of the Case
// Details page (docs/design/Case Review Page.png).
export default function DetailSectionCard({ title, trailing, children }) {
  return (
    <div className="w-full rounded-xl border border-border bg-surface p-5">
      <div className="flex items-center gap-3">
        <h3 className="flex-1 text-[16px] font-semibold text-text-primary">{title}</h3>
        {trailing}
      </div>
      <div className="h-4" />
      {children}
    </div>
  );
}
