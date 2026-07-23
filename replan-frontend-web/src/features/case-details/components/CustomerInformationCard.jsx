// "Customer Information" section (docs/design/Case Review Page.png). The
// national ID is masked for display only — the underlying model keeps the
// full documented value.
import { formatCurrency } from '../../../utils/formatters';
import DetailSectionCard from './DetailSectionCard';
import InfoField from './InfoField';

function ageFrom(birthDate, asOf) {
  const birth = new Date(birthDate);
  const of = new Date(asOf);
  let age = of.getFullYear() - birth.getFullYear();
  if (of.getMonth() < birth.getMonth() || (of.getMonth() === birth.getMonth() && of.getDate() < birth.getDate())) {
    age--;
  }
  return age;
}

export default function CustomerInformationCard({ detail }) {
  const age = ageFrom(detail.customerBirthDate, detail.createdAt);
  const maskedId =
    detail.customerNationalId.length > 4
      ? `${detail.customerNationalId.slice(0, -4)}xxxx`
      : detail.customerNationalId;

  return (
    <DetailSectionCard title="Customer Information">
      <div className="flex flex-col gap-4">
        <div className="flex gap-6">
          <div className="flex-1"><InfoField label="Full Name" value={detail.customerName} /></div>
          <div className="flex-1"><InfoField label="Age" value={age} /></div>
        </div>
        <div className="flex gap-6">
          <div className="flex-1"><InfoField label="Employer" value={detail.customerEmployer} /></div>
          <div className="flex-1">
            <InfoField label="Monthly Salary" value={`JOD ${formatCurrency(detail.customerMonthlySalary)}`} />
          </div>
        </div>
        <div className="flex gap-6">
          <div className="flex-1"><InfoField label="National ID" value={maskedId} mono /></div>
          <div className="flex-1">
            <InfoField label="Current Salary" value={`JOD ${formatCurrency(detail.customerNetSalary)}`} />
          </div>
        </div>
      </div>
    </DetailSectionCard>
  );
}
