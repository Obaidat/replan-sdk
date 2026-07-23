// Drives the Applications (Cases) page's data needs: the paginated/
// filtered/sorted list, plus the "All / Under Review / Need Info" filter-
// chip counts. Uses React Query for fetching/caching/loading states — no
// filtering/sorting/pagination logic lives in a component; every request
// goes through apiCasesService via a CasesQuery. Mirrors Flutter's
// features/cases/controllers/cases_controller.dart.
import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { apiCasesService } from '../services/apiCasesService';
import { createCasesQuery } from '../models/casesQuery';
import { CaseStatus } from '../../../constants/enums';

export const CASES_PAGE_SIZE = 7;

export function useCases(filters) {
  const query = createCasesQuery({ ...filters, pageSize: CASES_PAGE_SIZE });

  return useQuery({
    queryKey: ['cases', query],
    queryFn: () => apiCasesService.getCases(query),
    placeholderData: keepPreviousData,
  });
}

// Reuses the same GET /cases endpoint/fields the table uses (pageSize: 1,
// reading only `total`) rather than inventing a dedicated counts endpoint,
// so the filter-chip counts stay backed by the same data source as the
// table.
export function useCasesFilterCounts() {
  return useQuery({
    queryKey: ['cases-filter-counts'],
    queryFn: async () => {
      const [all, underReview, needInfo] = await Promise.all([
        apiCasesService.getCases(createCasesQuery({ page: 1, pageSize: 1 })),
        apiCasesService.getCases(createCasesQuery({ page: 1, pageSize: 1, status: CaseStatus.UNDER_REVIEW })),
        apiCasesService.getCases(createCasesQuery({ page: 1, pageSize: 1, status: CaseStatus.NEED_MORE_INFORMATION })),
      ]);
      return { all: all.total, underReview: underReview.total, needInfo: needInfo.total };
    },
  });
}
