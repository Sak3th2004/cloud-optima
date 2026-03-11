import { DashboardSummary } from '../api';

interface Props {
  summary: DashboardSummary | null;
}

export default function SummaryCards({ summary }: Props) {
  if (!summary) {
    return (
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        {Array.from({ length: 8 }).map((_, i) => (
          <div key={i} className="bg-white rounded-lg border border-slate-200 shadow-sm p-4 animate-pulse">
            <div className="h-3 bg-slate-200 rounded w-20 mb-2" />
            <div className="h-6 bg-slate-200 rounded w-16" />
          </div>
        ))}
      </div>
    );
  }

  const cards = [
    { label: 'Total Metrics', value: summary.totalMetrics.toLocaleString() },
    { label: 'Resources', value: summary.totalResources.toString() },
    { label: 'Avg CPU', value: `${summary.avgCpu}%` },
    { label: 'Avg Memory', value: `${summary.avgMemory}%` },
    { label: 'Monthly Cost', value: `$${summary.currentMonthlyCost.toLocaleString()}` },
    { label: 'Optimized Cost', value: `$${summary.optimizedMonthlyCost.toLocaleString()}` },
    { label: 'Cost Savings', value: `${summary.savingsPercent}%` },
    { label: 'Annual Savings', value: `$${summary.annualSavings.toLocaleString()}` },
  ];

  return (
    <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
      {cards.map((card) => (
        <div key={card.label} className="bg-white rounded-lg border border-slate-200 shadow-sm p-4">
          <p className="text-xs font-medium text-slate-500 uppercase tracking-wide">{card.label}</p>
          <p className="text-xl font-semibold text-slate-900 mt-1">{card.value}</p>
        </div>
      ))}
    </div>
  );
}
