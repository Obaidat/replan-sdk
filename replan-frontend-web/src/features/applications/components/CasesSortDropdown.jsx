// "Sort: Priority ⌄" control (docs/design/applications Page.png).
import { useEffect, useRef, useState } from 'react';
import { ChevronDown } from 'lucide-react';
import { CasesSortBy } from '../../../constants/enums';

const LABELS = {
  [CasesSortBy.PRIORITY]: 'Priority',
  [CasesSortBy.SUBMITTED_DATE]: 'Submitted',
  [CasesSortBy.LOAN_AMOUNT]: 'Loan Amount',
};

export default function CasesSortDropdown({ value, onChange }) {
  const [open, setOpen] = useState(false);
  const ref = useRef(null);

  useEffect(() => {
    function onClickOutside(e) {
      if (ref.current && !ref.current.contains(e.target)) setOpen(false);
    }
    document.addEventListener('mousedown', onClickOutside);
    return () => document.removeEventListener('mousedown', onClickOutside);
  }, []);

  return (
    <div className="relative" ref={ref}>
      <button
        onClick={() => setOpen((v) => !v)}
        className="flex items-center gap-1.5 rounded-lg border border-border bg-surface px-3.5 py-2.5 text-sm text-text-primary"
      >
        Sort: {LABELS[value]}
        <ChevronDown size={18} className="text-text-muted" />
      </button>
      {open && (
        <div className="absolute right-0 top-11 z-20 w-44 rounded-[10px] border border-border bg-surface p-1 shadow-lg">
          {Object.values(CasesSortBy).map((option) => (
            <button
              key={option}
              onClick={() => {
                setOpen(false);
                onChange(option);
              }}
              className="w-full rounded-md px-3 py-2 text-left text-sm text-text-primary hover:bg-neutral-bg"
            >
              {LABELS[option]}
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
