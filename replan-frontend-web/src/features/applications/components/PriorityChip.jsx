// Colored bar + label for a case's priority.
import { CasePriority } from '../../../constants/enums';

const CONFIG = {
  [CasePriority.HIGH]: { color: 'var(--color-danger)', label: 'High' },
  [CasePriority.MEDIUM]: { color: 'var(--color-warning)', label: 'Medium' },
  [CasePriority.LOW]: { color: 'var(--color-neutral)', label: 'Low' },
};

export default function PriorityChip({ priority }) {
  const { color, label } = CONFIG[priority];
  return (
    <span className="inline-flex items-center gap-2 text-sm text-text-primary">
      <span className="h-3.5 w-[3px]" style={{ backgroundColor: color }} />
      {label}
    </span>
  );
}
