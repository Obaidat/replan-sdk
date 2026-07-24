// Column headers + body (docs/design/History Page.png). Body state driven
// by the query result passed in from HistoryPage.
import { AlertCircle } from 'lucide-react';
import HistoryRow from './HistoryRow';

const HEADERS = [
  [3, 'CUSTOMER'],
  [2, 'DECISION'],
  [2, 'DATE'],
  [2, 'OFFICER'],
  [2, 'COMMITTEE'],
  [3, 'REASON'],
];

export default function HistoryTable({
  items,
  isLoading,
  isError,
  errorMessage,
  onRetry,
  expandedIds,
  onToggle,
  onCancelDecision,
  cancellingId,
}) {
  return (
    <div className="overflow-hidden rounded-xl border border-border bg-surface">
      <div className="flex gap-4 border-b border-divider px-4 py-3">
        {HEADERS.map(([flex, label]) => (
          <div key={label} style={{ flex }} className="text-[11px] font-semibold tracking-wide text-text-secondary">
            {label}
          </div>
        ))}
        <div className="w-[132px] shrink-0 text-[11px] font-semibold tracking-wide text-text-secondary">
          ACTIONS
        </div>
        <div className="w-5 shrink-0" />
      </div>

      {isLoading && (
        <div className="flex justify-center py-12">
          <span className="h-6 w-6 animate-spin rounded-full border-2 border-border border-t-accent" />
        </div>
      )}

      {!isLoading && isError && (
        <div className="flex flex-col items-center gap-3 py-12">
          <AlertCircle size={32} className="text-danger" />
          <p className="text-sm text-text-primary">{errorMessage}</p>
          <button onClick={onRetry} className="rounded-[10px] border border-border px-5 py-2.5 text-sm font-semibold">
            Retry
          </button>
        </div>
      )}

      {!isLoading && !isError && items.length === 0 && (
        <div className="flex justify-center py-12">
          <p className="text-sm text-text-secondary">No decided cases match your filters</p>
        </div>
      )}

      {!isLoading &&
        !isError &&
        items.map((item) => (
          <HistoryRow
            key={item.id}
            item={item}
            expanded={expandedIds.has(item.id)}
            onToggle={() => onToggle(item.id)}
            onCancelDecision={onCancelDecision}
            isCancelling={cancellingId === item.id}
          />
        ))}
    </div>
  );
}
