// Case Details page (docs/design/Case Review Page.png). Owns the
// committee's editable requested installment (with validation) and
// restructuring-scenario selection, and wires the three decision-panel
// actions. Mirrors Flutter's features/cases/views/case_details_view.dart +
// case_details_controller.dart.
import { useEffect, useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { AlertCircle, SearchX } from 'lucide-react';
import toast from 'react-hot-toast';
import {
  useAddNote,
  useCaseDetails,
  useCaseNotes,
  useDeleteNote,
  useSubmitDecision,
  useUpdateNote,
} from '../hooks/useCaseDetails';
import { DecisionType } from '../../../constants/enums';
import { ROUTES } from '../../../constants/routes';
import CaseDetailHeader from '../components/CaseDetailHeader';
import CustomerInformationCard from '../components/CustomerInformationCard';
import LoanInformationCard from '../components/LoanInformationCard';
import DocumentsCard from '../components/DocumentsCard';
import RestructuringScenariosCard from '../components/RestructuringScenariosCard';
import CaseNotesCard from '../components/CaseNotesCard';
import DecisionPanel from '../components/DecisionPanel';

function validateRequestedInstallment(value) {
  const trimmed = value.trim();
  if (!trimmed) return 'Requested installment is required.';
  const parsed = Number.parseFloat(trimmed);
  if (Number.isNaN(parsed)) return 'Enter a valid amount.';
  if (parsed <= 0) return 'Must be greater than zero.';
  return null;
}

export default function CaseDetailsPage() {
  const { id } = useParams();
  const caseId = Number.parseInt(id, 10) || 0;
  const navigate = useNavigate();

  const { data: detail, isLoading, isError, error, refetch } = useCaseDetails(caseId);
  const submitDecision = useSubmitDecision(caseId);
  const notesQuery = useCaseNotes(caseId);
  const addNote = useAddNote(caseId);
  const updateNote = useUpdateNote(caseId);
  const deleteNote = useDeleteNote(caseId);

  const [requestedInstallment, setRequestedInstallment] = useState('');
  const [requestedInstallmentError, setRequestedInstallmentError] = useState(null);
  const [selectedScenarioId, setSelectedScenarioId] = useState(null);
  const [comment, setComment] = useState('');

  // Populate editable fields once the case loads — mirrors
  // CaseDetailsController._populateEditableFields.
  useEffect(() => {
    if (!detail) return;
    const requested = detail.restructuringOrder?.requestedInstallment;
    setRequestedInstallment(requested == null ? '' : String(Math.round(requested)));
    setRequestedInstallmentError(null);
    // RestructuringScenarioResponse has no dedicated "recommended" flag —
    // `feasible` is the closest available signal, see RestructuringScenariosCard.
    const recommended = detail.restructuringScenarios.find((s) => s.feasible);
    setSelectedScenarioId(recommended ? recommended.id : null);
  }, [detail]);

  const handleRequestedInstallmentChange = (value) => {
    setRequestedInstallment(value);
    setRequestedInstallmentError(validateRequestedInstallment(value));
  };

  const submit = async (decisionType) => {
    const validationError = validateRequestedInstallment(requestedInstallment);
    setRequestedInstallmentError(validationError);
    if (validationError) {
      toast.error('Fix the requested installment before submitting a decision.');
      return;
    }
    try {
      await submitDecision.mutateAsync({
        decisionType,
        requestedInstallment: Number.parseFloat(requestedInstallment),
        selectedScenarioId,
        notes: comment.trim() || undefined,
      });
      setComment('');
      // Only after the backend has confirmed the decision — a failed
      // request leaves the committee member on the case.
      navigate(ROUTES.history);
    } catch (err) {
      toast.error(err?.message ?? 'Something went wrong. Please try again.');
    }
  };

  const handleAddNote = async (content) => {
    try {
      await addNote.mutateAsync(content);
    } catch (err) {
      toast.error(err?.message ?? 'Could not add the note. Please try again.');
    }
  };

  const handleUpdateNote = async (noteId, content) => {
    try {
      await updateNote.mutateAsync({ noteId, content });
    } catch (err) {
      toast.error(err?.message ?? 'Could not save the note. Please try again.');
    }
  };

  const handleDeleteNote = async (noteId) => {
    try {
      await deleteNote.mutateAsync(noteId);
    } catch (err) {
      toast.error(err?.message ?? 'Could not delete the note. Please try again.');
    }
  };

  if (caseId <= 0) {
    return (
      <EmptyState
        icon={<SearchX size={32} className="text-text-muted" />}
        title="No case selected."
        subtitle="Go back to Cases and select an application to review."
        actionLabel="Back to Cases"
        onAction={() => navigate(ROUTES.cases)}
      />
    );
  }

  if (isLoading) {
    return (
      <div className="flex justify-center py-24">
        <span className="h-8 w-8 animate-spin rounded-full border-2 border-border border-t-accent" />
      </div>
    );
  }

  if (isError) {
    return (
      <EmptyState
        icon={<AlertCircle size={32} className="text-danger" />}
        title={error?.message ?? 'Something went wrong. Please try again.'}
        actionLabel="Retry"
        onAction={refetch}
      />
    );
  }

  return (
    <div className="mx-auto flex w-full max-w-[900px] flex-col items-stretch gap-5">
      <CaseDetailHeader detail={detail} onBack={() => navigate(ROUTES.cases)} />
      <CustomerInformationCard detail={detail} />
      <LoanInformationCard
        detail={detail}
        requestedInstallment={requestedInstallment}
        onRequestedInstallmentChange={handleRequestedInstallmentChange}
        requestedInstallmentError={requestedInstallmentError}
      />
      <DocumentsCard documents={detail.documents} />
      <RestructuringScenariosCard
        scenarios={detail.restructuringScenarios}
        selectedScenarioId={selectedScenarioId}
        onSelect={setSelectedScenarioId}
      />
      <CaseNotesCard
        notes={notesQuery.data ?? []}
        isLoading={notesQuery.isLoading}
        isError={notesQuery.isError}
        errorMessage={notesQuery.error?.message ?? 'Could not load notes.'}
        onRetry={notesQuery.refetch}
        onAdd={handleAddNote}
        onUpdate={handleUpdateNote}
        onDelete={handleDeleteNote}
        isAdding={addNote.isPending}
        isUpdating={updateNote.isPending}
        isDeleting={deleteNote.isPending}
      />
      <DecisionPanel
        detail={detail}
        comment={comment}
        onCommentChange={setComment}
        isSubmitting={submitDecision.isPending}
        onApprove={() => submit(DecisionType.APPROVED)}
        onReject={() => submit(DecisionType.REJECTED)}
        onRequestMoreInfo={() => submit(DecisionType.NEED_MORE_INFORMATION)}
      />
    </div>
  );
}

function EmptyState({ icon, title, subtitle, actionLabel, onAction }) {
  return (
    <div className="mx-auto flex w-full max-w-[900px] flex-col items-center gap-3 py-24 text-center">
      {icon}
      <p className="text-sm text-text-primary">{title}</p>
      {subtitle && <p className="text-sm text-text-secondary">{subtitle}</p>}
      <button onClick={onAction} className="mt-1 rounded-[10px] border border-border px-5 py-2.5 text-sm font-semibold">
        {actionLabel}
      </button>
    </div>
  );
}
