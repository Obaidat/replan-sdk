import { RestructuringType } from '../../../constants/enums';

const CONFIG = {
  [RestructuringType.FAST_PAY]: { color: 'var(--color-restructure-fastpay)', label: 'Fast Pay' },
  [RestructuringType.EASY_PAY]: { color: 'var(--color-restructure-easypay)', label: 'Easy Pay' },
};

export default function RestructuringTypeChip({ restructuringType }) {
  const { color, label } = CONFIG[restructuringType];
  return (
    <span className="inline-flex items-center gap-1.5 text-[13px] font-semibold" style={{ color }}>
      <span className="h-[7px] w-[7px] rounded-full" style={{ backgroundColor: color }} />
      {label}
    </span>
  );
}
