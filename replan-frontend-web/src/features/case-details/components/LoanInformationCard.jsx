// "Loan Information" section. currentInstallment/originalAmount/
// remainingBalance are documented read-only fields; requestedInstallment
// (from restructuringOrder) is editable by the committee member before a
// decision is submitted — the edited value is owned by CaseDetailsPage and
// sent along with the decision, not written back through this widget
// directly. Mirrors Flutter's
// features/cases/widgets/loan_information_card.dart.
import { ArrowRight } from 'lucide-react';
import { formatCurrency } from '../../../utils/formatters';
import DetailSectionCard from './DetailSectionCard';
import InfoField from './InfoField';

export default function LoanInformationCard({
  detail,
  requestedInstallment,
  onRequestedInstallmentChange,
  requestedInstallmentError,
}) {
  const order = detail.restructuringOrder;

  return (
    <DetailSectionCard title="Loan Information">
      <div className="flex flex-col items-stretch gap-4">
        <div className="flex items-start">
          <div className="flex-1">
            <InfoField label="Current Installment" value={`JOD ${formatCurrency(detail.currentInstallment)} / mo`} />
          </div>
          <div className="px-3 pt-5">
            <ArrowRight size={16} className="text-text-muted" />
          </div>
          {order && (
            <div className="flex-1">
              <label className="text-xs text-text-secondary">Requested Installment</label>
              <div className="mt-1 flex items-center rounded-lg border border-border px-3 py-2.5">
                <span className="text-sm font-semibold text-text-primary">JOD&nbsp;</span>
                <input
                  value={requestedInstallment}
                  onChange={(e) => onRequestedInstallmentChange(e.target.value.replace(/[^\d.]/g, ''))}
                  inputMode="decimal"
                  className="w-full bg-transparent text-sm font-semibold text-text-primary focus:outline-none"
                />
                <span className="text-sm font-semibold text-text-primary">&nbsp;/ mo</span>
              </div>
              {requestedInstallmentError && (
                <p className="mt-1 text-xs text-danger">{requestedInstallmentError}</p>
              )}
            </div>
          )}
        </div>

        <div className="flex gap-6">
          <div className="flex-1">
            <InfoField label="Original Loan Amount" value={`JOD ${formatCurrency(detail.originalAmount)}`} />
          </div>
          <div className="flex-1">
            <InfoField label="Remaining Balance" value={`JOD ${formatCurrency(detail.remainingBalance)}`} />
          </div>
        </div>

        {order && (
          <>
            <div className="flex gap-6">
              <div className="flex-1">
                <InfoField
                  label="Requested Term"
                  value={`${order.requestedTermMonths} months (from ${order.currentTermMonths})`}
                />
              </div>
              <div className="flex-1">
                <InfoField label="Restructure Type" value={order.restructureType} />
              </div>
            </div>
            <div>
              <span className="text-xs text-text-secondary">Reason for Restructuring</span>
              <div className="mt-2 rounded-lg bg-background p-3.5">
                <p className="text-sm text-text-primary">&ldquo;{order.reasonText}&rdquo;</p>
              </div>
            </div>
          </>
        )}
      </div>
    </DetailSectionCard>
  );
}
