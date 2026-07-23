// "Personal Information" section. Name -> fullName, Role -> jobTitle
// (the design's "Role" label shows a free-text title like "Credit
// Officer", matching jobTitle — the documented `role` field is a closed
// enum, not this), Email -> email (read-only), Phone -> phone.
import ProfileSectionCard from './ProfileSectionCard';
import ProfileInfoRow from './ProfileInfoRow';

export default function PersonalInformationSection({ employee }) {
  return (
    <ProfileSectionCard title="PERSONAL INFORMATION">
      <div className="divide-y divide-divider">
        <ProfileInfoRow label="Name" value={employee.fullName} />
        <ProfileInfoRow label="Role" value={employee.jobTitle} />
        <ProfileInfoRow label="Email" value={employee.email} />
        <ProfileInfoRow label="Phone" value={employee.phone} />
      </div>
    </ProfileSectionCard>
  );
}
