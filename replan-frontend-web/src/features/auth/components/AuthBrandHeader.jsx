// Brand mark shown above the login card (docs/design/Frame.png). Also
// reused in the shared TopNav (see src/components/TopNav.jsx) since it's a
// genuinely identical, zero-variation mark across every page.
import { Check } from 'lucide-react';

export default function AuthBrandHeader() {
  return (
    <div className="flex items-center justify-center gap-2.5">
      <div className="flex h-7 w-7 items-center justify-center rounded-lg bg-primary">
        <Check size={16} className="text-on-primary" />
      </div>
      <span className="text-[16px] font-semibold leading-tight text-text-primary">
        Loan Restructuring
      </span>
    </div>
  );
}
