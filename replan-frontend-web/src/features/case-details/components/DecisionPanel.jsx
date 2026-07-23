// Sticky "Decision" bar (docs/design/Case Review Page.png): Approve /
// Reject / Request More Information, an optional comment, and the current
// status. Once a decision exists (case.decision != null — set after
// Approve/Reject, which are terminal and remove the case from the Cases
// pipeline), the action buttons are replaced by the decision outcome so
// the panel never offers to re-decide a closed case. Mirrors Flutter's
// features/cases/widgets/decision_panel.dart.
import { Check, X, Info } from 'lucide-react';
import { formatDate } from '../../../utils/formatters';
import DecisionChip from '../../../components/DecisionChip';
import StatusChip from '../../applications/components/StatusChip';

export default function DecisionPanel({
  detail,
  comment,
  onCommentChange,
  isSubmitting,
  onApprove,
  onReject,
  onRequestMoreInfo,
}) {
  const { decision } = detail;

  return (
    <div className="rounded-xl border border-border bg-surface px-5 py-4">
      {decision ? (
        <div className="flex flex-wrap items-center gap-3">
          <span className="text-[11px] font-semibold tracking-wide text-text-secondary">DECISION</span>
          <DecisionChip decisionType={decision.decisionType} />
          <span className="text-sm text-text-secondary">
            Decided {formatDate(decision.decidedAt)} by {decision.decidedByName}
          </span>
        </div>
      ) : (
        <div className="flex flex-wrap items-center gap-3">
          <span className="text-[11px] font-semibold tracking-wide text-text-secondary">DECISION</span>
          <button
            onClick={onApprove}
            disabled={isSubmitting}
            className="flex items-center gap-1.5 rounded-[10px] bg-success px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-60"
          >
            <Check size={16} />
            Approve
          </button>
          <button
            onClick={onReject}
            disabled={isSubmitting}
            className="flex items-center gap-1.5 rounded-[10px] border border-danger px-4 py-2.5 text-sm font-semibold text-danger disabled:opacity-60"
          >
            <X size={16} />
            Reject
          </button>
          <button
            onClick={onRequestMoreInfo}
            disabled={isSubmitting}
            className="flex items-center gap-1.5 rounded-[10px] border border-border px-4 py-2.5 text-sm font-semibold text-text-primary disabled:opacity-60"
          >
            <Info size={16} />
            Request More Information
          </button>
          <input
            value={comment}
            onChange={(e) => onCommentChange(e.target.value)}
            placeholder="Add a comment for the record (optional)"
            className="w-64 rounded-[10px] border border-border bg-surface px-3.5 py-2.5 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none focus:ring-1 focus:ring-accent"
          />
          <div className="rounded-lg border border-border bg-background px-3 py-2.5">
            <StatusChip status={detail.status} />
          </div>
        </div>
      )}
    </div>
  );
}
