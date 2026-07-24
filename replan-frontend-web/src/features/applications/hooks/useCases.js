// Drives the Applications (Cases) page's data needs: the paginated/
// filtered/sorted list, plus the "All / Under Review / Need Info" filter-
// chip counts. Uses React Query for fetching/caching/loading states — no
// filtering/sorting/pagination logic lives in a component; every request
// goes through apiCasesService via a CasesQuery. Mirrors Flutter's
// features/cases/controllers/cases_controller.dart.
import { useMemo } from 'react';
import { useQuery, keepPreviousData } from '@tanstack/react-query';
import { apiCasesService } from '../services/apiCasesService';
import { createCasesQuery } from '../models/casesQuery';
import { CaseStatus } from '../../../constants/enums';

export const CASES_PAGE_SIZE = 7;

export function useCases({ search, status, sortBy, sortDescending, page }) {
  // Rebuilt only when a filter actually changes, rather than on every
  // render of the page. React Query hashes the key either way, so this is
  // not about avoiding refetches — it keeps the query object (and the
  // queryFn closure over it) referentially stable so the fetch identity
  // matches the filters one-to-one.
  const query = useMemo(
    () => createCasesQuery({ search, status, sortBy, sortDescending, page, pageSize: CASES_PAGE_SIZE }),
    [search, status, sortBy, sortDescending, page]
  );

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
