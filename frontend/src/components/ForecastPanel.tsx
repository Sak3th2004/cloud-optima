import { ForecastResult } from '../api';
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
  Cell,
} from 'recharts';

interface Props {
  forecast: ForecastResult | null;
}

export default function ForecastPanel({ forecast }: Props) {
  if (!forecast || !forecast.confidenceScore) {
    return (
      <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
        <h3 className="text-sm font-semibold text-slate-700 mb-2">AI Forecast</h3>
        <p className="text-sm text-slate-400">No forecast data available.</p>
      </div>
    );
  }

  const components = [
    { name: 'EMA', value: forecast.emaComponent, color: '#3b82f6' },
    { name: 'Linear Reg', value: forecast.linearRegressionComponent, color: '#10b981' },
    { name: 'LSTM Trend', value: forecast.lstmTrendComponent, color: '#8b5cf6' },
    { name: 'Predicted CPU', value: forecast.predictedCpu, color: '#f59e0b' },
    { name: 'Predicted Mem', value: forecast.predictedMemory, color: '#ef4444' },
  ];

  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-sm font-semibold text-slate-700">AI Forecast (Hybrid Model)</h3>
        <span className="text-xs font-medium px-2 py-1 rounded-full bg-slate-100 text-slate-600">
          Confidence: {forecast.confidenceScore}%
        </span>
      </div>

      <ResponsiveContainer width="100%" height={200}>
        <BarChart data={components}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="name" tick={{ fontSize: 10 }} stroke="#94a3b8" />
          <YAxis domain={[0, 100]} tick={{ fontSize: 11 }} stroke="#94a3b8" />
          <Tooltip
            contentStyle={{
              backgroundColor: '#fff',
              border: '1px solid #e2e8f0',
              borderRadius: '8px',
              fontSize: '12px',
            }}
          />
          <Bar dataKey="value" radius={[4, 4, 0, 0]}>
            {components.map((entry, index) => (
              <Cell key={index} fill={entry.color} />
            ))}
          </Bar>
        </BarChart>
      </ResponsiveContainer>

      <div className="mt-3 text-xs text-slate-500">
        Horizon: {forecast.forecastHorizon} | Model: EMA(35%) + LR(35%) + LSTM(30%)
      </div>
    </div>
  );
}
