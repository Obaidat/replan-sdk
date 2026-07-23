// Colored dot + label for a decision outcome (Approved/Rejected/Need
// Info). Shared between the History table and the Case Details decision
// panel — both need to render the exact same terminal-outcome chip.
import { DecisionType } from '../constants/enums';

const CONFIG = {
  [DecisionType.APPROVED]: { color: 'var(--color-success)', label: 'Approved' },
  [DecisionType.REJECTED]: { color: 'var(--color-danger)', label: 'Rejected' },
  [DecisionType.NEED_MORE_INFORMATION]: { color: 'var(--color-neutral)', label: 'Need Info' },
};

export default function DecisionChip({ decisionType }) {
  const { color, label } = CONFIG[decisionType];
  return (
    <span className="inline-flex items-center gap-1.5 text-[13px] font-semibold" style={{ color }}>
      <span className="h-1.5 w-1.5 rounded-full" style={{ backgroundColor: color }} />
      {label}
    </span>
  );
}
