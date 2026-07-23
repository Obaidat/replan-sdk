// Column headers + body (docs/design/applications Page.png). Body state
// (loading/error/empty/list) driven by the query result passed in from
// ApplicationsPage.
import { AlertCircle } from 'lucide-react';
import ApplicationRow from './ApplicationRow';

const HEADERS = [
  [3, 'CUSTOMER'],
  [2, 'LOAN AMOUNT'],
  [2, 'RESTRUCTURING TYPE'],
  [2, 'STATUS'],
  [2, 'SUBMITTED'],
  [1, 'PRIORITY'],
  [2, 'NEED INFO STATE'],
];

export default function ApplicationsTable({ items, isLoading, isError, errorMessage, onRetry, onRowClick }) {
  return (
    <div className="overflow-hidden rounded-xl border border-border bg-surface">
      <div className="flex gap-4 border-b border-divider px-4 py-3">
        {HEADERS.map(([flex, label]) => (
          <div key={label} style={{ flex }} className="text-[11px] font-semibold tracking-wide text-text-secondary">
            {label}
          </div>
        ))}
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
          <p className="text-sm text-text-secondary">No cases match your filters</p>
        </div>
      )}

      {!isLoading &&
        !isError &&
        items.map((item) => <ApplicationRow key={item.id} item={item} onClick={() => onRowClick(item)} />)}
    </div>
  );
}
