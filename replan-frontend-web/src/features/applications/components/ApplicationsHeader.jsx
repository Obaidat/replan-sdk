// "Cases" title + subtitle (docs/design/applications Page.png).
export default function ApplicationsHeader() {
  return (
    <div className="flex flex-col items-start">
      <h1 className="text-[28px] font-bold leading-tight text-text-primary">Cases</h1>
      <p className="mt-1 text-sm text-text-secondary">
        Review and decide on incoming loan restructuring requests
      </p>
    </div>
  );
}
