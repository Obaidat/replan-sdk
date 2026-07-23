// "History" title + subtitle (docs/design/History Page.png). Unlike the
// Cases page, the design shows no stats line here.
export default function HistoryHeader() {
  return (
    <div className="flex flex-col items-start">
      <h1 className="text-[28px] font-bold leading-tight text-text-primary">History</h1>
      <p className="mt-1 text-sm text-text-secondary">Every decided restructuring case, with the full record</p>
    </div>
  );
}
