// Drives the History page's data needs: the paginated/filtered/sorted list
// of decided cases, plus the "All / Approved / Rejected" filter-chip
// counts. Reuses apiCasesService (same repository the applications and
// case-details features use) per the same rationale the Flutter source
// used to extend CasesRepository rather than add a separate
// HistoryRepository. Mirrors Flutter's
// features/history/controllers/history_controller.dart.
import { useMutation, useQuery, useQueryClient, keepPreviousData } from '@tanstack/react-query';
import { apiCasesService } from '../../applications/services/apiCasesService';
import { DecisionType, HistoryDateRange, HistorySortBy } from '../../../constants/enums';

export const HISTORY_PAGE_SIZE = 6;

function createHistoryQuery({ page, pageSize, search, decisionType, dateRange, sortBy }) {
  return {
    page,
    pageSize,
    search,
    decisionType,
    dateRange: dateRange ?? HistoryDateRange.LAST_90_DAYS,
    sortBy: sortBy ?? HistorySortBy.DECIDED_AT_DESC,
  };
}

export function useHistory(filters) {
  const query = createHistoryQuery({ ...filters, pageSize: HISTORY_PAGE_SIZE });
  return useQuery({
    queryKey: ['history', query],
    queryFn: () => apiCasesService.getHistory(query),
    placeholderData: keepPreviousData,
  });
}

export function useHistoryFilterCounts(dateRange) {
  return useQuery({
    queryKey: ['history-filter-counts', dateRange],
    queryFn: async () => {
      const [all, approved, rejected] = await Promise.all([
        apiCasesService.getHistory(createHistoryQuery({ page: 1, pageSize: 1, dateRange })),
        apiCasesService.getHistory(
          createHistoryQuery({ page: 1, pageSize: 1, dateRange, decisionType: DecisionType.APPROVED })
        ),
        apiCasesService.getHistory(
          createHistoryQuery({ page: 1, pageSize: 1, dateRange, decisionType: DecisionType.REJECTED })
        ),
      ]);
      return { all: all.total, approved: approved.total, rejected: rejected.total };
    },
  });
}

// Undoing a decision moves a case out of History and back into the active
// Cases pipeline, so both feature's lists (and their filter-chip counts)
// are invalidated — the affected tables refresh in place, with no page
// reload.
export function useCancelDecision() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (caseId) => apiCasesService.cancelDecision(caseId),
    onSuccess: (_data, caseId) => {
      queryClient.invalidateQueries({ queryKey: ['history'] });
      queryClient.invalidateQueries({ queryKey: ['history-filter-counts'] });
      queryClient.invalidateQueries({ queryKey: ['cases'] });
      queryClient.invalidateQueries({ queryKey: ['cases-filter-counts'] });
      queryClient.invalidateQueries({ queryKey: ['case', caseId] });
      queryClient.invalidateQueries({ queryKey: ['case-notes', caseId] });
    },
  });
}
