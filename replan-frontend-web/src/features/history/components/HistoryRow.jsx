// One row of the History table (docs/design/History Page.png), with an
// expandable detail panel. The design's expanded panel also shows an
// "Original -> Restructured" figure and an "AI Recommendation", but
// GET /history has no fields for either — the expanded panel below is
// limited to documented fields rather than inventing the missing two.
import { ChevronDown, ChevronUp, Undo2 } from 'lucide-react';
import { formatCurrency, formatDate } from '../../../utils/formatters';
import { LoanType } from '../../../constants/enums';
import DecisionChip from '../../../components/DecisionChip';

const LOAN_TYPE_LABEL = {
  [LoanType.PERSONAL]: 'Personal',
  [LoanType.BUSINESS]: 'Business',
  [LoanType.EDUCATION]: 'Education',
  [LoanType.OTHER]: 'Other',
};

function Detail({ label, value }) {
  return (
    <div className="flex flex-col items-start">
      <span className="text-xs text-text-secondary">{label}</span>
      <span className="mt-1 text-sm text-text-primary">{value}</span>
    </div>
  );
}

export default function HistoryRow({ item, expanded, onToggle, onCancelDecision, isCancelling }) {
  return (
    <div>
      <div
        onClick={onToggle}
        className="flex cursor-pointer items-center gap-4 border-b border-divider px-4 py-3.5 hover:bg-neutral-bg/40"
      >
        <div className="flex-[3] min-w-0">
          <p className="truncate text-sm font-semibold text-text-primary">{item.customerName}</p>
          <p className="mt-0.5 truncate text-xs text-text-secondary">{item.applicationNumber}</p>
        </div>
        <div className="flex-[2]">
          <DecisionChip decisionType={item.decisionType} />
        </div>
        <div className="flex-[2] text-sm text-text-primary">{formatDate(item.decidedAt)}</div>
        <div className="flex-[2] text-sm text-text-primary">{item.decidedByName ?? '—'}</div>
        {/* committeeName is only set when the deciding officer is a
            COMMITTEE_HEAD (see CaseService#deriveCommitteeName) — null
            otherwise. */}
        <div className="flex-[2] text-sm text-text-primary">{item.committeeName ?? '—'}</div>
        <div className="flex-[3] truncate text-sm text-text-primary">{item.decisionNotes || '—'}</div>
        <div className="w-[132px] shrink-0">
          <button
            onClick={(e) => {
              // The whole row is a toggle; the action must not expand it.
              e.stopPropagation();
              onCancelDecision(item);
            }}
            disabled={isCancelling}
            title="Return this case to Under Review"
            className="flex items-center gap-1.5 rounded-[10px] border border-border px-3 py-2 text-xs font-semibold text-text-primary hover:border-danger hover:text-danger disabled:opacity-60"
          >
            <Undo2 size={14} />
            Cancel Decision
          </button>
        </div>
        <div className="w-5 shrink-0 text-text-muted">
          {expanded ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
        </div>
      </div>
      {expanded && (
        <div className="flex items-start gap-6 bg-background px-4 py-4">
          <div className="flex-[2]">
            <Detail label="Committee Note" value={item.decisionNotes || '—'} />
          </div>
          <div className="flex-1">
            <Detail label="Account" value={`Acct ${item.accountNumber} · ${LOAN_TYPE_LABEL[item.loanType]}`} />
          </div>
          <div className="flex-1">
            <Detail label="Remaining Balance" value={`JOD ${formatCurrency(item.remainingBalance)}`} />
          </div>
        </div>
      )}
    </div>
  );
}
