// A "Label / Value" pair, reused across Customer Information and Loan
// Information (docs/design/Case Review Page.png).
export default function InfoField({ label, value, mono = false }) {
  return (
    <div className="flex flex-col items-start">
      <span className="text-xs text-text-secondary">{label}</span>
      <span className={`mt-1 text-sm font-semibold text-text-primary ${mono ? 'font-mono' : ''}`}>{value}</span>
    </div>
  );
}
