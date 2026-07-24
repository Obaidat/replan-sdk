// Case notes section of the Case Details page. Notes are rendered oldest
// first so a newly added note lands at the end of the list, and every
// add/edit/delete round-trips to the backend and re-reads the notes query,
// so what's on screen is always the persisted state.
import { useState } from 'react';
import { Pencil, Trash2, Loader2 } from 'lucide-react';
import { formatDate } from '../../../utils/formatters';
import DetailSectionCard from './DetailSectionCard';
import ConfirmDialog from '../../../components/ConfirmDialog';

function initials(name) {
  if (!name) return '?';
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('');
}

export default function CaseNotesCard({
  notes,
  isLoading,
  isError,
  errorMessage,
  onRetry,
  onAdd,
  onUpdate,
  onDelete,
  isAdding,
  isUpdating,
  isDeleting,
}) {
  const [draft, setDraft] = useState('');
  const [editingId, setEditingId] = useState(null);
  const [editDraft, setEditDraft] = useState('');
  const [pendingDelete, setPendingDelete] = useState(null);

  const submitAdd = async () => {
    const content = draft.trim();
    if (!content || isAdding) return;
    await onAdd(content);
    setDraft('');
  };

  const startEdit = (note) => {
    setEditingId(note.id);
    setEditDraft(note.content);
  };

  const cancelEdit = () => {
    setEditingId(null);
    setEditDraft('');
  };

  const submitEdit = async (noteId) => {
    const content = editDraft.trim();
    if (!content || isUpdating) return;
    await onUpdate(noteId, content);
    cancelEdit();
  };

  const confirmDelete = async () => {
    if (!pendingDelete) return;
    await onDelete(pendingDelete.id);
    setPendingDelete(null);
  };

  return (
    <DetailSectionCard
      title="Notes"
      trailing={
        <span className="text-xs text-text-secondary">
          {notes.length} {notes.length === 1 ? 'note' : 'notes'}
        </span>
      }
    >
      {isLoading && (
        <div className="flex justify-center py-8">
          <span className="h-6 w-6 animate-spin rounded-full border-2 border-border border-t-accent" />
        </div>
      )}

      {!isLoading && isError && (
        <div className="flex flex-col items-center gap-3 py-8">
          <p className="text-sm text-text-primary">{errorMessage}</p>
          <button
            onClick={onRetry}
            className="rounded-[10px] border border-border px-5 py-2.5 text-sm font-semibold text-text-primary"
          >
            Retry
          </button>
        </div>
      )}

      {!isLoading && !isError && notes.length === 0 && (
        <p className="py-4 text-sm text-text-secondary">No notes on this case yet.</p>
      )}

      {!isLoading && !isError && notes.length > 0 && (
        <ul className="flex flex-col">
          {notes.map((note) => (
            <li key={note.id} className="border-b border-divider py-3 first:pt-0 last:border-b-0">
              <div className="flex items-start gap-3">
                <span className="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-neutral-bg text-[11px] font-semibold text-text-secondary">
                  {initials(note.authorName)}
                </span>
                <div className="min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <span className="text-sm font-semibold text-text-primary">{note.authorName}</span>
                    <span className="text-xs text-text-muted">{formatDate(note.createdAt)}</span>
                    {note.edited && <span className="text-xs text-text-muted">· edited</span>}
                  </div>

                  {editingId === note.id ? (
                    <div className="mt-2 flex flex-col gap-2">
                      <textarea
                        value={editDraft}
                        onChange={(e) => setEditDraft(e.target.value)}
                        rows={3}
                        className="w-full rounded-[10px] border border-border bg-surface px-3.5 py-2.5 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none focus:ring-1 focus:ring-accent"
                      />
                      <div className="flex gap-2">
                        <button
                          onClick={() => submitEdit(note.id)}
                          disabled={isUpdating || !editDraft.trim()}
                          className="rounded-[10px] bg-accent px-4 py-2 text-sm font-semibold text-white disabled:opacity-60"
                        >
                          {isUpdating ? 'Saving…' : 'Save'}
                        </button>
                        <button
                          onClick={cancelEdit}
                          disabled={isUpdating}
                          className="rounded-[10px] border border-border px-4 py-2 text-sm font-semibold text-text-primary disabled:opacity-60"
                        >
                          Cancel
                        </button>
                      </div>
                    </div>
                  ) : (
                    <p className="mt-1 whitespace-pre-wrap break-words text-sm text-text-primary">
                      {note.content}
                    </p>
                  )}
                </div>

                {editingId !== note.id && (
                  <div className="flex shrink-0 items-center gap-1">
                    <button
                      onClick={() => startEdit(note)}
                      aria-label="Edit note"
                      title="Edit note"
                      className="rounded-md p-2 text-text-muted hover:bg-neutral-bg hover:text-text-primary"
                    >
                      <Pencil size={16} />
                    </button>
                    <button
                      onClick={() => setPendingDelete(note)}
                      aria-label="Delete note"
                      title="Delete note"
                      className="rounded-md p-2 text-text-muted hover:bg-danger-bg hover:text-danger"
                    >
                      <Trash2 size={16} />
                    </button>
                  </div>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}

      <div className="mt-4 flex flex-col gap-2 border-t border-divider pt-4">
        <textarea
          value={draft}
          onChange={(e) => setDraft(e.target.value)}
          rows={2}
          placeholder="Add a note to this case"
          className="w-full rounded-[10px] border border-border bg-surface px-3.5 py-2.5 text-sm text-text-primary placeholder:text-text-muted focus:border-accent focus:outline-none focus:ring-1 focus:ring-accent"
        />
        <div className="flex justify-end">
          <button
            onClick={submitAdd}
            disabled={isAdding || !draft.trim()}
            className="flex items-center gap-1.5 rounded-[10px] bg-accent px-4 py-2.5 text-sm font-semibold text-white disabled:opacity-60"
          >
            {isAdding && <Loader2 size={16} className="animate-spin" />}
            Add Note
          </button>
        </div>
      </div>

      <ConfirmDialog
        open={pendingDelete !== null}
        title="Delete this note?"
        message="The note will be permanently removed from this case. This cannot be undone."
        confirmLabel="Delete Note"
        isBusy={isDeleting}
        onConfirm={confirmDelete}
        onCancel={() => setPendingDelete(null)}
      />
    </DetailSectionCard>
  );
}
