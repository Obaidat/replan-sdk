// Small modal confirmation used before destructive actions (cancelling a
// committee decision, deleting a note). Rendered inline by the owning page
// rather than through a portal, matching the app's existing dropdown
// components which also stay in the React tree.
import { useEffect } from 'react';

export default function ConfirmDialog({
  open,
  title,
  message,
  confirmLabel = 'Confirm',
  cancelLabel = 'Cancel',
  destructive = true,
  isBusy = false,
  onConfirm,
  onCancel,
}) {
  useEffect(() => {
    if (!open) return undefined;
    function onKeyDown(e) {
      if (e.key === 'Escape' && !isBusy) onCancel();
    }
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [open, isBusy, onCancel]);

  if (!open) return null;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 px-4">
      <div
        role="dialog"
        aria-modal="true"
        aria-label={title}
        className="w-full max-w-[420px] rounded-xl border border-border bg-surface p-5 shadow-lg"
      >
        <h3 className="text-[16px] font-semibold text-text-primary">{title}</h3>
        {message && <p className="mt-2 text-sm text-text-secondary">{message}</p>}
        <div className="mt-5 flex justify-end gap-2">
          <button
            onClick={onCancel}
            disabled={isBusy}
            className="rounded-[10px] border border-border px-4 py-2.5 text-sm font-semibold text-text-primary disabled:opacity-60"
          >
            {cancelLabel}
          </button>
          <button
            onClick={onConfirm}
            disabled={isBusy}
            className={`rounded-[10px] px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-60 ${
              destructive ? 'bg-danger' : 'bg-accent'
            }`}
          >
            {isBusy ? 'Working…' : confirmLabel}
          </button>
        </div>
      </div>
    </div>
  );
}
