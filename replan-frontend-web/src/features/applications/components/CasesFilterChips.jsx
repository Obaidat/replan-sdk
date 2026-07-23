// "All / Under Review / Need Info" quick filters (docs/design/applications
// Page.png).
import { CaseStatus } from '../../../constants/enums';

export default function CasesFilterChips({ selected, allCount, underReviewCount, needInfoCount, onSelect }) {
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
      {chip('Under Review', underReviewCount, CaseStatus.UNDER_REVIEW)}
      {chip('Need Info', needInfoCount, CaseStatus.NEED_MORE_INFORMATION)}
    </div>
  );
}
