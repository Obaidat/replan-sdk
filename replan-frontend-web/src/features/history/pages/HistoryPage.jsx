// History page (docs/design/History Page.png). Owns search/filter/
// date-range/page/expanded-row state and passes it down; every request
// goes through useHistory -> apiCasesService. Mirrors Flutter's
// features/history/views/history_view.dart + history_controller.dart.
import { useEffect, useRef, useState } from 'react';
import toast from 'react-hot-toast';
import HistoryHeader from '../components/HistoryHeader';
import HistorySearchField from '../components/HistorySearchField';
import HistoryFilterChips from '../components/HistoryFilterChips';
import HistoryDateRangeDropdown from '../components/HistoryDateRangeDropdown';
import HistoryTable from '../components/HistoryTable';
import PaginationWidget from '../../../components/PaginationWidget';
import ConfirmDialog from '../../../components/ConfirmDialog';
import { useHistory, useHistoryFilterCounts, useCancelDecision, HISTORY_PAGE_SIZE } from '../hooks/useHistory';
import { HistoryDateRange } from '../../../constants/enums';

export default function HistoryPage() {
  const [search, setSearch] = useState('');
  const [decisionTypeFilter, setDecisionTypeFilter] = useState(null);
  const [dateRange, setDateRange] = useState(HistoryDateRange.LAST_90_DAYS);
  const [page, setPage] = useState(1);
  const [expandedIds, setExpandedIds] = useState(new Set());
  const [pendingCancel, setPendingCancel] = useState(null);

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

  const { data, isLoading, isError, error, refetch } = useHistory({
    search: debouncedSearch || undefined,
    decisionType: decisionTypeFilter ?? undefined,
    dateRange,
    page,
  });
  const { data: counts } = useHistoryFilterCounts(dateRange);
  const cancelDecision = useCancelDecision();

  const toggleExpanded = (id) => {
    setExpandedIds((prev) => {
      const next = new Set(prev);
      if (next.has(id)) next.delete(id);
      else next.add(id);
      return next;
    });
  };

  const confirmCancel = async () => {
    if (!pendingCancel) return;
    try {
      await cancelDecision.mutateAsync(pendingCancel.id);
      toast.success(`${pendingCancel.applicationNumber} is back under review.`);
      setPendingCancel(null);
    } catch (err) {
      toast.error(err?.message ?? 'Could not cancel the decision. Please try again.');
    }
  };

  return (
    <div className="mx-auto flex w-full max-w-[1400px] flex-col items-stretch">
      <HistoryHeader />
      <div className="h-6" />
      <HistorySearchField onChange={setSearch} />
      <div className="h-4" />
      <div className="flex items-center gap-4">
        <div className="flex-1">
          <HistoryFilterChips
            selected={decisionTypeFilter}
            allCount={counts?.all ?? 0}
            approvedCount={counts?.approved ?? 0}
            rejectedCount={counts?.rejected ?? 0}
            onSelect={(value) => {
              setDecisionTypeFilter(value);
              setPage(1);
            }}
          />
        </div>
        <HistoryDateRangeDropdown
          value={dateRange}
          onChange={(value) => {
            setDateRange(value);
            setPage(1);
          }}
        />
      </div>
      <div className="h-5" />
      <HistoryTable
        items={data?.items ?? []}
        isLoading={isLoading}
        isError={isError}
        errorMessage={error?.message ?? 'Something went wrong. Please try again.'}
        onRetry={refetch}
        expandedIds={expandedIds}
        onToggle={toggleExpanded}
        onCancelDecision={setPendingCancel}
        cancellingId={cancelDecision.isPending ? pendingCancel?.id : null}
      />
      <div className="h-4" />
      <PaginationWidget
        page={page}
        pageSize={HISTORY_PAGE_SIZE}
        total={data?.total ?? 0}
        totalPages={data?.totalPages ?? 1}
        onPageChange={setPage}
      />
      <ConfirmDialog
        open={pendingCancel !== null}
        title="Cancel this decision?"
        message={
          pendingCancel
            ? `${pendingCancel.applicationNumber} (${pendingCancel.customerName}) will return to Under Review, ` +
              'leave History and reappear on the Cases page. The recorded decision will be removed.'
            : ''
        }
        confirmLabel="Cancel Decision"
        cancelLabel="Keep Decision"
        isBusy={cancelDecision.isPending}
        onConfirm={confirmCancel}
        onCancel={() => setPendingCancel(null)}
      />
    </div>
  );
}
