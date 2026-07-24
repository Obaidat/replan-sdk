// Colored dot + label for a case's review status. Three values exist —
// SUBMITTED, UNDER_REVIEW and NEED_MORE_INFORMATION — because a decided
// case leaves the Cases pipeline entirely; see DecisionChip (history
// feature) for how a terminal decision outcome is shown instead.
import { CaseStatus } from '../../../constants/enums';

const CONFIG = {
  [CaseStatus.SUBMITTED]: { color: 'var(--color-warning)', label: 'Submitted' },
  [CaseStatus.UNDER_REVIEW]: { color: 'var(--color-accent)', label: 'Under Review' },
  [CaseStatus.NEED_MORE_INFORMATION]: { color: 'var(--color-neutral)', label: 'Need Info' },
};

const FALLBACK = { color: 'var(--color-neutral)', label: 'Unknown' };

export default function StatusChip({ status }) {
  const { color, label } = CONFIG[status] ?? FALLBACK;
  return (
    <span className="inline-flex items-center gap-1.5 text-[13px] font-semibold" style={{ color }}>
      <span className="h-1.5 w-1.5 rounded-full" style={{ backgroundColor: color }} />
      {label}
    </span>
  );
}
