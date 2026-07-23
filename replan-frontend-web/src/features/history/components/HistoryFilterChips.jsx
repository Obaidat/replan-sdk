// "All / Approved / Rejected" quick filters (docs/design/History Page.png).
import { DecisionType } from '../../../constants/enums';

export default function HistoryFilterChips({ selected, allCount, approvedCount, rejectedCount, onSelect }) {
  const chip = (label, count, value) => {
    const isActive = selected === value;
    return (
      <button
        key={label}
        onClick={() => onSelect(value)}
        className={`flex items-center gap-1.5 rounded-lg border px-3.5 py-2.5 text-sm font-semibold ${
          isActive ? 'border-primary bg-primary text-on-primary' : 'border-border bg-surface text-text-primary'
        }`}
      >
        {label}
        <span className={isActive ? 'text-xs text-on-primary/80' : 'text-xs text-text-secondary'}>{count}</span>
      </button>
    );
  };

  return (
    <div className="flex gap-2">
      {chip('All', allCount, null)}
      {chip('Approved', approvedCount, DecisionType.APPROVED)}
      {chip('Rejected', rejectedCount, DecisionType.REJECTED)}
    </div>
  );
}
