// Edit form for the fields PATCH /users/me actually accepts (fullName,
// phone, branch, jobTitle — email and role are not in that request body,
// so they aren't editable here). The resting page shows no inline edit
// fields — this dialog is the interactive overlay reached via
// "Change photo", the only edit affordance the design provides.
import { useEffect } from 'react';
import { useForm } from 'react-hook-form';

function Field({ label, error, ...inputProps }) {
  return (
    <div className="flex flex-col items-stretch">
      <label className="mb-2 text-sm font-semibold text-text-primary">{label}</label>
      <input
        {...inputProps}
        className={`rounded-[10px] border bg-surface px-3.5 py-3 text-sm text-text-primary focus:outline-none focus:ring-1 ${
          error ? 'border-danger focus:border-danger focus:ring-danger' : 'border-border focus:border-accent focus:ring-accent'
        }`}
      />
      {error && <p className="mt-1 text-xs text-danger">{error}</p>}
    </div>
  );
}

export default function EditProfileDialog({ employee, isSaving, onSave, onClose }) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm({
    defaultValues: {
      fullName: employee.fullName,
      phone: employee.phone,
      branch: employee.branch,
      jobTitle: employee.jobTitle,
    },
  });

  // Close on Escape, matching the modal-dismiss affordance of Flutter's
  // showDialog.
  useEffect(() => {
    function onKeyDown(e) {
      if (e.key === 'Escape') onClose();
    }
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [onClose]);

  const submit = async (values) => {
    const saved = await onSave(values);
    if (saved) onClose();
  };

  return (
    <div className="fixed inset-0 z-30 flex items-center justify-center bg-black/40 p-4">
      <div className="w-full max-w-[420px] rounded-2xl bg-surface p-6">
        <h3 className="text-[16px] font-semibold text-text-primary">Edit Profile</h3>
        <div className="h-5" />
        <form onSubmit={handleSubmit(submit)} className="flex flex-col items-stretch gap-4">
          <Field
            label="Full Name"
            error={errors.fullName?.message}
            {...register('fullName', { required: 'Full name is required' })}
          />
          <Field
            label="Phone"
            error={errors.phone?.message}
            {...register('phone', {
              required: 'Phone is required',
              pattern: { value: /^0\d{9}$/, message: 'Enter a valid phone number' },
            })}
          />
          <Field
            label="Branch"
            error={errors.branch?.message}
            {...register('branch', { required: 'Branch is required' })}
          />
          <Field
            label="Job Title"
            error={errors.jobTitle?.message}
            {...register('jobTitle', { required: 'Job title is required' })}
          />

          <div className="mt-2 flex gap-3">
            <button
              type="button"
              onClick={onClose}
              className="flex-1 rounded-[10px] border border-border px-5 py-3.5 text-sm font-semibold text-text-primary"
            >
              Cancel
            </button>
            <button
              type="submit"
              disabled={isSaving}
              className="flex flex-1 items-center justify-center rounded-[10px] bg-primary px-5 py-3.5 text-sm font-semibold text-on-primary disabled:opacity-60"
            >
              {isSaving ? (
                <span className="h-[18px] w-[18px] animate-spin rounded-full border-2 border-on-primary/30 border-t-on-primary" />
              ) : (
                'Save'
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
