import { CostAnalysis } from '../api';
import {
  PieChart,
  Pie,
  Cell,
  ResponsiveContainer,
  Tooltip,
} from 'recharts';

interface Props {
  cost: CostAnalysis | null;
}

export default function CostPanel({ cost }: Props) {
  if (!cost || !cost.currentMonthlyCost) {
    return (
      <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
        <h3 className="text-sm font-semibold text-slate-700 mb-2">Cost Optimization</h3>
        <p className="text-sm text-slate-400">No cost analysis available.</p>
      </div>
    );
  }

  const pieData = [
    { name: 'Optimized Cost', value: cost.optimizedMonthlyCost },
    { name: 'Savings', value: cost.monthlySavings },
  ];

  const COLORS = ['#3b82f6', '#10b981'];

  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <h3 className="text-sm font-semibold text-slate-700 mb-4">Cost Optimization</h3>

      <div className="flex items-center gap-6">
        <ResponsiveContainer width={140} height={140}>
          <PieChart>
            <Pie
              data={pieData}
              cx="50%"
              cy="50%"
              innerRadius={35}
              outerRadius={60}
              dataKey="value"
              stroke="none"
            >
              {pieData.map((_, index) => (
                <Cell key={index} fill={COLORS[index]} />
              ))}
            </Pie>
            <Tooltip
              formatter={(value: number) => `$${value.toFixed(2)}`}
              contentStyle={{
                backgroundColor: '#fff',
                border: '1px solid #e2e8f0',
                borderRadius: '8px',
                fontSize: '12px',
              }}
            />
          </PieChart>
        </ResponsiveContainer>

        <div className="space-y-2 text-sm flex-1">
          <div className="flex justify-between">
            <span className="text-slate-500">Current Monthly</span>
            <span className="font-medium">${cost.currentMonthlyCost.toLocaleString()}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Optimized Monthly</span>
            <span className="font-medium">${cost.optimizedMonthlyCost.toLocaleString()}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Monthly Savings</span>
            <span className="font-medium text-green-600">${cost.monthlySavings.toLocaleString()}</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Reduction</span>
            <span className="font-semibold text-green-600">{cost.savingsPercent}%</span>
          </div>
          <div className="flex justify-between">
            <span className="text-slate-500">Annual Savings</span>
            <span className="font-semibold text-green-600">${cost.annualProjectedSavings.toLocaleString()}</span>
          </div>
        </div>
      </div>

      <div className="mt-4 p-3 bg-slate-50 rounded-lg">
        <p className="text-xs text-slate-600 font-medium mb-1">Strategy</p>
        <p className="text-xs text-slate-500">{cost.optimizationStrategy}</p>
      </div>

      <div className="mt-2 text-xs text-slate-400">
        Metrics analyzed: {cost.totalMetricsAnalyzed} | Wasted resources: {cost.wastedResourcePercent}%
      </div>
    </div>
  );
}
