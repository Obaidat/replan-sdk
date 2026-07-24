// "< Back to Cases" + customer name + priority badge + application meta
// line (docs/design/Case Review Page.png).
import { ChevronLeft } from 'lucide-react';
import { formatDate } from '../../../utils/formatters';
import PriorityChip from '../../applications/components/PriorityChip';

export default function CaseDetailHeader({ detail, onBack }) {
  return (
    <div className="flex flex-col items-start">
      <button onClick={onBack} className="flex items-center gap-0.5 text-sm text-text-secondary">
        <ChevronLeft size={18} />
        Back to Cases
      </button>
      <div className="mt-3 flex items-center gap-3">
        <h1 className="text-[28px] font-bold leading-tight text-text-primary">{detail.customerName}</h1>
        <PriorityChip priority={detail.priority} />
      </div>
      <p className="mt-1.5 text-sm text-text-secondary">
        {detail.applicationNumber} &nbsp;·&nbsp; Submitted {formatDate(detail.createdAt)} &nbsp;·&nbsp; Officer:{' '}
        {detail.assignedOfficerName ?? 'Unassigned'}
      </p>
    </div>
  );
}
