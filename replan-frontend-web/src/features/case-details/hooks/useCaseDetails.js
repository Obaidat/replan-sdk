// Drives the Case Details page's data needs: fetching a case by id, the
// case's notes, and the mutations a committee member can perform (submit a
// decision, then follow up with a status patch for NEED_MORE_INFORMATION;
// add/edit/delete notes). Mirrors Flutter's
// features/cases/controllers/case_details_controller.dart, minus the
// editable-field state that now lives in the page component via
// react-hook-form.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiCasesService } from '../../applications/services/apiCasesService';
import { CaseStatus, DecisionType } from '../../../constants/enums';

// docs/api.md POST /cases/{id}/decision requires a committeeName, but the
// Case Review design has no UI to choose one on this page — using the
// exact sample value from api.md as a placeholder until product/design
// defines how this should be selected.
const DEFAULT_COMMITTEE_NAME = 'Committee A';

export const caseQueryKey = (caseId) => ['case', caseId];
export const caseNotesQueryKey = (caseId) => ['case-notes', caseId];

export function useCaseDetails(caseId) {
  return useQuery({
    queryKey: caseQueryKey(caseId),
    queryFn: () => apiCasesService.getCaseById(caseId),
    enabled: caseId > 0,
  });
}

// Notes are their own query rather than being read off the case detail
// payload, so an add/edit/delete only has to refetch the (small) notes
// list to bring the page back in sync with the backend.
export function useCaseNotes(caseId) {
  return useQuery({
    queryKey: caseNotesQueryKey(caseId),
    queryFn: () => apiCasesService.getNotes(caseId),
    enabled: caseId > 0,
  });
}

export function useSubmitDecision(caseId) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: async ({ decisionType, requestedInstallment, selectedScenarioId, notes }) => {
      await apiCasesService.submitDecision(caseId, {
        decisionType,
        committeeName: DEFAULT_COMMITTEE_NAME,
        requestedInstallment,
        selectedScenarioId,
        notes,
      });
      if (decisionType === DecisionType.NEED_MORE_INFORMATION) {
        await apiCasesService.updateCase(caseId, { status: CaseStatus.NEED_MORE_INFORMATION });
      }
    },
    onSuccess: () => {
      // Dropped rather than invalidated: an APPROVED/REJECTED case is no
      // longer "active", so GET /cases/{id} would 404. Invalidating would
      // fire that refetch against the page we are about to leave; removing
      // clears the stale entry and the next visit fetches fresh.
      queryClient.removeQueries({ queryKey: caseQueryKey(caseId) });
      queryClient.removeQueries({ queryKey: caseNotesQueryKey(caseId) });
      queryClient.invalidateQueries({ queryKey: ['cases'] });
      queryClient.invalidateQueries({ queryKey: ['cases-filter-counts'] });
      // A new decision belongs in History, so its lists are now stale too.
      queryClient.invalidateQueries({ queryKey: ['history'] });
      queryClient.invalidateQueries({ queryKey: ['history-filter-counts'] });
    },
  });
}

// Add / edit / delete all invalidate the same notes query, so the list on
// the page re-renders from the backend's state without a manual refresh.
function useNoteMutation(caseId, mutationFn) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: caseNotesQueryKey(caseId) });
      queryClient.invalidateQueries({ queryKey: caseQueryKey(caseId) });
    },
  });
}

export function useAddNote(caseId) {
  return useNoteMutation(caseId, (content) => apiCasesService.addNote(caseId, { content }));
}

export function useUpdateNote(caseId) {
  return useNoteMutation(caseId, ({ noteId, content }) =>
    apiCasesService.updateNote(caseId, noteId, { content })
  );
}

export function useDeleteNote(caseId) {
  return useNoteMutation(caseId, (noteId) => apiCasesService.deleteNote(caseId, noteId));
}
