// Parameters casesService.getCases() accepts. search/status/priority/page/
// pageSize and sortBy/sortDescending all map 1:1 to GET /cases query
// parameters — sorting is applied by the database (see
// LoanCaseRepository.findActiveCases), never over the page of rows the
// client happens to be holding. Mirrors Flutter's
// features/cases/models/cases_query.dart.
import { CasesSortBy } from '../../../constants/enums';

export function createCasesQuery({
  page,
  pageSize,
  search,
  status,
  priority,
  sortBy = CasesSortBy.PRIORITY,
  sortDescending = true,
} = {}) {
  return { page, pageSize, search, status, priority, sortBy, sortDescending };
}
