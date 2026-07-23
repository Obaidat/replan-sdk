// Search input for the Applications table (docs/design/applications
// Page.png). NOTE: the placeholder mentions "national ID", but GET /cases
// does not return a national ID on list items — search matches against
// customer name, application number and account number only. Kept as-is
// per "never modify the design".
import { Search } from 'lucide-react';

export default function CasesSearchField({ onChange }) {
  return (
    <div className="relative flex items-center">
      <Search size={20} className="pointer-events-none absolute left-3.5 text-text-muted" />
      <input
        onChange={(e) => onChange(e.target.value)}
        placeholder="Search by customer name, national ID, or application ID"
        className="w-full rounded-[10px] border border-border bg-surface py-3.5 pl-11 pr-16 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none focus:ring-1 focus:ring-accent"
      />
      <span className="absolute right-3.5 rounded-md border border-border bg-background px-2 py-1 text-xs text-text-secondary">
        ⌘K
      </span>
    </div>
  );
}
