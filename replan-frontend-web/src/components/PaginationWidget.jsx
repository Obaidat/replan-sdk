// "Showing X-Y of Z" + page number buttons (docs/design/applications
// Page.png, History Page.png). Purely presentational — page math is owned
// by each feature's hook. Shared between Applications and History since
// the two are visually and behaviorally identical (the Flutter source
// duplicated this per-feature under its own migration constraints — see
// TopNav.jsx for the same note).
export default function PaginationWidget({ page, pageSize, total, totalPages, onPageChange }) {
  if (total === 0) return null;

  const start = (page - 1) * pageSize + 1;
  const end = Math.min(start + pageSize - 1, total);

  return (
    <div className="flex items-center justify-between">
      <span className="text-xs text-text-secondary">
        Showing {start}–{end} of {total}
      </span>
      <div className="flex gap-2">
        {Array.from({ length: totalPages }, (_, i) => i + 1).map((pageNumber) => {
          const isActive = pageNumber === page;
          return (
            <button
              key={pageNumber}
              onClick={() => onPageChange(pageNumber)}
              className={`flex h-8 w-8 items-center justify-center rounded-lg border text-sm font-semibold ${
                isActive
                  ? 'border-primary bg-primary text-on-primary'
                  : 'border-border bg-surface text-text-primary hover:bg-neutral-bg'
              }`}
            >
              {pageNumber}
            </button>
          );
        })}
      </div>
    </div>
  );
}
