// One row of the Applications table (docs/design/applications Page.png).
// Purely presentational: reads a case list item, reports clicks.
import { ChevronRight } from 'lucide-react';
import { formatCurrency, formatDate } from '../../../utils/formatters';
import StatusChip from './StatusChip';
import PriorityChip from './PriorityChip';
import RestructuringTypeChip from './RestructuringTypeChip';
import NeedInfoChip from './NeedInfoChip';

export default function ApplicationRow({ item, onClick }) {
  return (
    <div
      onClick={onClick}
      className="flex cursor-pointer items-center gap-4 border-b border-divider px-4 py-3.5 hover:bg-neutral-bg/40"
    >
      <div className="flex-[3] min-w-0">
        <p className="truncate text-sm font-semibold text-text-primary">{item.customerName}</p>
        {/* GET /cases does not return a national ID for list items (only case
            detail does), so this subtitle uses the documented account number
            instead of the masked ID shown in the design. */}
        <p className="mt-0.5 truncate text-xs text-text-secondary">
          Acct {item.accountNumber} · {item.applicationNumber}
        </p>
      </div>
      <div className="flex-[2] min-w-0">
        <p className="text-sm font-semibold text-text-primary">JOD {formatCurrency(item.remainingBalance)}</p>
        <p className="mt-0.5 text-xs text-text-secondary">
          Req. JOD {formatCurrency(item.requestedInstallment)}/mo
        </p>
      </div>
      <div className="flex-[2]">
        <RestructuringTypeChip restructuringType={item.restructuringType} />
      </div>
      <div className="flex-[2]">
        <StatusChip status={item.status} />
      </div>
      <div className="flex-[2] text-sm text-text-primary">{formatDate(item.createdAt)}</div>
      <div className="flex-1">
        <PriorityChip priority={item.priority} />
      </div>
      <div className="flex-[2]">
        <NeedInfoChip status={item.status} />
      </div>
      <ChevronRight size={18} className="w-5 shrink-0 text-text-muted" />
    </div>
  );
}
