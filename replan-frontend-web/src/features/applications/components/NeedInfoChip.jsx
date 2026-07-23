// "Need Info State" column (docs/design/applications Page.png). NOT a
// field returned by GET /cases — derived purely for presentation from the
// documented `status` field.
import { Clock, Check } from 'lucide-react';
import { CaseStatus } from '../../../constants/enums';

export default function NeedInfoChip({ status }) {
  const needed = status === CaseStatus.NEED_MORE_INFORMATION;
  const color = needed ? 'text-warning' : 'text-text-secondary';
  return (
    <span className={`inline-flex items-center gap-1.5 text-sm ${color}`}>
      {needed ? <Clock size={14} /> : <Check size={14} />}
      {needed ? 'Needed' : 'Complete'}
    </span>
  );
}
