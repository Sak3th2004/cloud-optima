import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from 'recharts';

interface Props {
  data: Record<string, unknown>[];
  resourceId: string;
}

export default function TimeSeriesChart({ data, resourceId }: Props) {
  if (data.length === 0) {
    return (
      <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
        <h3 className="text-sm font-semibold text-slate-700 mb-2">Resource Metrics - {resourceId}</h3>
        <p className="text-sm text-slate-400">No time series data available. Ingest metrics or run a simulation.</p>
      </div>
    );
  }

  const formatted = data.map((d, i) => ({
    ...d,
    index: i + 1,
  }));

  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <h3 className="text-sm font-semibold text-slate-700 mb-4">Resource Metrics - {resourceId}</h3>
      <ResponsiveContainer width="100%" height={300}>
        <LineChart data={formatted}>
          <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
          <XAxis dataKey="index" tick={{ fontSize: 11 }} stroke="#94a3b8" />
          <YAxis domain={[0, 100]} tick={{ fontSize: 11 }} stroke="#94a3b8" />
          <Tooltip
            contentStyle={{
              backgroundColor: '#fff',
              border: '1px solid #e2e8f0',
              borderRadius: '8px',
              fontSize: '12px',
            }}
          />
          <Legend wrapperStyle={{ fontSize: '12px' }} />
          <Line type="monotone" dataKey="cpu" stroke="#3b82f6" strokeWidth={2} dot={false} name="CPU %" />
          <Line type="monotone" dataKey="memory" stroke="#10b981" strokeWidth={2} dot={false} name="Memory %" />
          <Line type="monotone" dataKey="networkIn" stroke="#f59e0b" strokeWidth={1} dot={false} name="Net In" />
          <Line type="monotone" dataKey="networkOut" stroke="#ef4444" strokeWidth={1} dot={false} name="Net Out" />
        </LineChart>
      </ResponsiveContainer>
    </div>
  );
}
