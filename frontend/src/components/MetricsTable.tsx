import { CloudMetric, PageData } from '../api';

interface Props {
  data: PageData<CloudMetric> | null;
  search: string;
  onSearchChange: (v: string) => void;
  page: number;
  onPageChange: (p: number) => void;
}

export default function MetricsTable({ data, search, onSearchChange, page, onPageChange }: Props) {
  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-sm font-semibold text-slate-700">Metrics History</h3>
        <input
          type="text"
          placeholder="Search by resource ID or type..."
          value={search}
          onChange={(e) => {
            onSearchChange(e.target.value);
            onPageChange(0);
          }}
          className="border border-slate-300 rounded-md px-3 py-1.5 text-sm w-64 focus:outline-none focus:ring-2 focus:ring-slate-400"
        />
      </div>

      {!data || data.content.length === 0 ? (
        <p className="text-sm text-slate-400 py-8 text-center">
          No metrics found. Ingest some metrics or run a simulation.
        </p>
      ) : (
        <>
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="border-b border-slate-200">
                  <th className="text-left py-2 px-2 text-xs font-medium text-slate-500 uppercase">Resource</th>
                  <th className="text-left py-2 px-2 text-xs font-medium text-slate-500 uppercase">Type</th>
                  <th className="text-right py-2 px-2 text-xs font-medium text-slate-500 uppercase">CPU</th>
                  <th className="text-right py-2 px-2 text-xs font-medium text-slate-500 uppercase">Memory</th>
                  <th className="text-right py-2 px-2 text-xs font-medium text-slate-500 uppercase">Net In</th>
                  <th className="text-right py-2 px-2 text-xs font-medium text-slate-500 uppercase">Net Out</th>
                  <th className="text-right py-2 px-2 text-xs font-medium text-slate-500 uppercase">Connections</th>
                  <th className="text-left py-2 px-2 text-xs font-medium text-slate-500 uppercase">Region</th>
                  <th className="text-left py-2 px-2 text-xs font-medium text-slate-500 uppercase">Timestamp</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((m) => (
                  <tr key={m.id} className="border-b border-slate-100 hover:bg-slate-50">
                    <td className="py-2 px-2 font-medium text-slate-700">{m.resourceId}</td>
                    <td className="py-2 px-2 text-slate-500">{m.resourceType}</td>
                    <td className="py-2 px-2 text-right">{m.cpuUtilization.toFixed(1)}%</td>
                    <td className="py-2 px-2 text-right">{m.memoryUtilization.toFixed(1)}%</td>
                    <td className="py-2 px-2 text-right">{m.networkIn.toFixed(0)}</td>
                    <td className="py-2 px-2 text-right">{m.networkOut.toFixed(0)}</td>
                    <td className="py-2 px-2 text-right">{m.activeConnections}</td>
                    <td className="py-2 px-2 text-slate-500">{m.region}</td>
                    <td className="py-2 px-2 text-slate-400 text-xs">
                      {new Date(m.timestamp).toLocaleString()}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex items-center justify-between mt-4">
            <p className="text-xs text-slate-500">
              Page {data.number + 1} of {data.totalPages} ({data.totalElements} total)
            </p>
            <div className="flex gap-2">
              <button
                onClick={() => onPageChange(Math.max(0, page - 1))}
                disabled={page === 0}
                className="px-3 py-1 border border-slate-300 rounded-md text-sm disabled:opacity-40 hover:bg-slate-50"
              >
                Previous
              </button>
              <button
                onClick={() => onPageChange(page + 1)}
                disabled={page >= data.totalPages - 1}
                className="px-3 py-1 border border-slate-300 rounded-md text-sm disabled:opacity-40 hover:bg-slate-50"
              >
                Next
              </button>
            </div>
          </div>
        </>
      )}
    </div>
  );
}
