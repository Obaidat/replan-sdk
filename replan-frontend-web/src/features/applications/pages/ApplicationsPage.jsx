// Applications (Cases) list page (docs/design/applications Page.png).
// Owns search/filter/sort/page state and passes it down; every request
// goes through useCases -> apiCasesService via a CasesQuery. Mirrors
// Flutter's features/cases/views/cases_list_view.dart.
import { useEffect, useRef, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import ApplicationsHeader from '../components/ApplicationsHeader';
import CasesSearchField from '../components/CasesSearchField';
import CasesFilterChips from '../components/CasesFilterChips';
import CasesSortDropdown from '../components/CasesSortDropdown';
import ApplicationsTable from '../components/ApplicationsTable';
import PaginationWidget from '../../../components/PaginationWidget';
import { useCases, useCasesFilterCounts, CASES_PAGE_SIZE } from '../hooks/useCases';
import { CasesSortBy } from '../../../constants/enums';
import { ROUTES } from '../../../constants/routes';

export default function ApplicationsPage() {
  const navigate = useNavigate();
  const [search, setSearch] = useState('');
  const [statusFilter, setStatusFilter] = useState(null);
  // One piece of state, so choosing a sort is a single re-render instead
  // of one per setState.
  const [sort, setSort] = useState({ by: CasesSortBy.PRIORITY, descending: true });
  const [page, setPage] = useState(1);

  const debounceRef = useRef(null);
  const [debouncedSearch, setDebouncedSearch] = useState('');

  useEffect(() => {
    clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => {
      setDebouncedSearch(search);
      setPage(1);
    }, 400);
    return () => clearTimeout(debounceRef.current);
  }, [search]);

  const { data, isLoading, isError, error, refetch } = useCases({
    search: debouncedSearch || undefined,
    status: statusFilter ?? undefined,
    sortBy: sort.by,
    sortDescending: sort.descending,
    page,
  });
  const { data: counts } = useCasesFilterCounts();

  const handleSortChange = (value) => {
    setSort((prev) => ({ by: value, descending: prev.by === value ? !prev.descending : true }));
    // Page 3 of the old ordering is meaningless under the new one.
    setPage(1);
  };

  return (
    <div className="mx-auto flex w-full max-w-[1400px] flex-col items-stretch">
      <ApplicationsHeader />
      <div className="h-6" />
      <CasesSearchField onChange={setSearch} />
      <div className="h-4" />
      <div className="flex items-center gap-4">
        <div className="flex-1">
          <CasesFilterChips
            selected={statusFilter}
            allCount={counts?.all ?? 0}
            underReviewCount={counts?.underReview ?? 0}
            needInfoCount={counts?.needInfo ?? 0}
            onSelect={(value) => {
              setStatusFilter(value);
              setPage(1);
            }}
          />
        </div>
        <CasesSortDropdown value={sort.by} onChange={handleSortChange} />
      </div>
      <div className="h-5" />
      <ApplicationsTable
        items={data?.items ?? []}
        isLoading={isLoading}
        isError={isError}
        errorMessage={error?.message ?? 'Something went wrong. Please try again.'}
        onRetry={refetch}
        onRowClick={(item) => navigate(ROUTES.caseDetail(item.id))}
      />
      <div className="h-4" />
      <PaginationWidget
        page={page}
        pageSize={CASES_PAGE_SIZE}
        total={data?.total ?? 0}
        totalPages={data?.totalPages ?? 1}
        onPageChange={setPage}
      />
    </div>
  );
}
