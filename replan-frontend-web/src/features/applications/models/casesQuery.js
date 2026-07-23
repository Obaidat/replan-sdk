// Parameters casesService.getCases() accepts. search/status/priority/page/
// pageSize map 1:1 to documented GET /cases query parameters.
// sortBy/sortDescending do not — sorting is not a documented query
// parameter today, so it's forwarded to the backend as a best-effort extra
// param rather than applied client-side. Mirrors Flutter's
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
