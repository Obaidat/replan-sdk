// "Restructuring Scenarios" section. The backend returns exactly three
// scenarios; every figure shown here is read directly from the scenario —
// nothing is computed in React. Clicking a scenario just highlights the
// committee member's pick (selection state owned by CaseDetailsPage).
// Field names follow com.replan.ai.dto.response.RestructuringScenarioResponse:
// loanDurationMonths (not termMonths), totalPayment (not totalRepayment),
// notes (not description), feasible (not recommended — there is no
// dedicated "recommended" flag, so the feasible one doubles as the
// pre-selected default; see CaseDetailsPage).
import { formatCurrency } from '../../../utils/formatters';
import DetailSectionCard from './DetailSectionCard';

function ScenarioTile({ scenario, selected, onClick }) {
  return (
    <button
      onClick={onClick}
      className={`flex flex-1 flex-col items-start rounded-[10px] border p-3.5 text-left ${
        selected ? 'border-[1.5px] border-accent bg-background' : 'border-border bg-surface'
      }`}
    >
      <div className="flex w-full items-center gap-2">
        <span className="flex-1 text-sm font-semibold text-text-primary">{scenario.name}</span>
        {scenario.feasible && (
          <span className="rounded-md bg-success-bg px-2 py-0.5 text-xs text-success">Recommended</span>
        )}
      </div>
      <div className="h-3" />
      <span className="text-[16px] font-semibold text-text-primary">
        JOD {formatCurrency(scenario.monthlyInstallment)} / mo
      </span>
      <span className="mt-0.5 text-xs text-text-secondary">{scenario.loanDurationMonths} months</span>
      <span className="mt-2 text-xs text-text-secondary">
        Total repayment: JOD {formatCurrency(scenario.totalPayment)}
      </span>
      <p className="mt-2.5 text-sm text-text-primary">{scenario.notes}</p>
    </button>
  );
}

export default function RestructuringScenariosCard({ scenarios, selectedScenarioId, onSelect }) {
  return (
    <DetailSectionCard title="Restructuring Scenarios">
      <div className="flex items-stretch gap-4">
        {scenarios.map((scenario) => (
          <ScenarioTile
            key={scenario.id}
            scenario={scenario}
            selected={selectedScenarioId === scenario.id}
            onClick={() => onSelect(scenario.id)}
          />
        ))}
      </div>
    </DetailSectionCard>
  );
}
