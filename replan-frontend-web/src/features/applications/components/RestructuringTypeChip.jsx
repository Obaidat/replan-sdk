import { RestructuringType } from '../../../constants/enums';

const CONFIG = {
  [RestructuringType.FAST_PAY]: { color: 'var(--color-restructure-fastpay)', label: 'Fast Pay' },
  [RestructuringType.EASY_PAY]: { color: 'var(--color-restructure-easypay)', label: 'Easy Pay' },
};

// GET /cases returns restructuringType: null for cases opened manually
// (not through the customer's mobile self-service flow), so this must not
// assume a match exists in CONFIG.
const FALLBACK = { color: 'var(--color-neutral)', label: 'Not specified' };

export default function RestructuringTypeChip({ restructuringType }) {
  const { color, label } = CONFIG[restructuringType] ?? FALLBACK;
  return (
    <span className="inline-flex items-center gap-1.5 text-[13px] font-semibold" style={{ color }}>
      <span className="h-[7px] w-[7px] rounded-full" style={{ backgroundColor: color }} />
      {label}
    </span>
  );
}
