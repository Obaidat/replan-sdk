// "Documents" section (docs/design/Case Review Page.png). Every row is
// clickable — the underlying file comes from the API (document.fileUrl)
// and officers/committee members need to be able to open it, not just see
// its verification status.
import { FileText, CheckCircle2, Clock, ExternalLink } from 'lucide-react';
import toast from 'react-hot-toast';
import { DocumentStatus } from '../../../constants/enums';
import DetailSectionCard from './DetailSectionCard';

const STATUS_CONFIG = {
  [DocumentStatus.VERIFIED]: { color: 'text-success', label: 'Verified' },
  [DocumentStatus.PENDING]: { color: 'text-warning', label: 'Pending' },
  [DocumentStatus.REJECTED]: { color: 'text-danger', label: 'Rejected' },
};

function openDocument(document) {
  if (!document.fileUrl) {
    toast.error('This document has no file available yet.');
    return;
  }
  window.open(document.fileUrl, '_blank', 'noopener,noreferrer');
}

function DocumentRow({ document }) {
  const { color, label } = STATUS_CONFIG[document.status];
  return (
    <button
      onClick={() => openDocument(document)}
      className="flex w-full items-center gap-2.5 py-1 text-left"
    >
      <FileText size={18} className="text-text-secondary" />
      <span className="flex-1 text-sm text-text-primary">{document.name}</span>
      {document.status === DocumentStatus.VERIFIED ? (
        <CheckCircle2 size={14} className={color} />
      ) : (
        <Clock size={14} className={color} />
      )}
      <span className={`text-[13px] font-semibold ${color}`}>{label}</span>
      <ExternalLink size={14} className="text-text-muted" />
    </button>
  );
}

export default function DocumentsCard({ documents }) {
  return (
    <DetailSectionCard title="Documents">
      <div className="flex flex-col">
        {documents.map((document, i) => (
          <div key={document.id}>
            {i > 0 && <div className="my-3 h-px bg-divider" />}
            <DocumentRow document={document} />
          </div>
        ))}
      </div>
    </DetailSectionCard>
  );
}
