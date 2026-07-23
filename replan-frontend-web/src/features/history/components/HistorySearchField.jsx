// Search input for the History table (docs/design/History Page.png).
import { Search } from 'lucide-react';

export default function HistorySearchField({ onChange }) {
  return (
    <div className="relative flex items-center">
      <Search size={20} className="pointer-events-none absolute left-3.5 text-text-muted" />
      <input
        onChange={(e) => onChange(e.target.value)}
        placeholder="Search by customer name, national ID, or application ID"
        className="w-full rounded-[10px] border border-border bg-surface py-3.5 pl-11 pr-4 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none focus:ring-1 focus:ring-accent"
      />
    </div>
  );
}
