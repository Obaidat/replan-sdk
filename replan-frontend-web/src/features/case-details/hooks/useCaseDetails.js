// Drives the Case Details page's data needs: fetching a case by id, and
// the two mutations a committee member can perform (submit a decision,
// then follow up with a status patch for NEED_MORE_INFORMATION). Mirrors
// Flutter's features/cases/controllers/case_details_controller.dart, minus
// the editable-field state that now lives in the page component via
// react-hook-form.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { apiCasesService } from '../../applications/services/apiCasesService';
import { CaseStatus, DecisionType } from '../../../constants/enums';

// docs/api.md POST /cases/{id}/decision requires a committeeName, but the
// Case Review design has no UI to choose one on this page — using the
// exact sample value from api.md as a placeholder until product/design
// defines how this should be selected.
const DEFAULT_COMMITTEE_NAME = 'Committee A';

export function useCaseDetails(caseId) {
  return useQuery({
    queryKey: ['case', caseId],
    queryFn: () => apiCasesService.getCaseById(caseId),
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
      queryClient.invalidateQueries({ queryKey: ['case', caseId] });
      queryClient.invalidateQueries({ queryKey: ['cases'] });
      queryClient.invalidateQueries({ queryKey: ['cases-filter-counts'] });
    },
  });
}
