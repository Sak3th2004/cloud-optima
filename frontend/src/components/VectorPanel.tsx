import { VectorSearchResult } from '../api';

interface Props {
  results: VectorSearchResult[];
  resourceId: string;
}

export default function VectorPanel({ results, resourceId }: Props) {
  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <h3 className="text-sm font-semibold text-slate-700 mb-1">Pinecone Vector Search</h3>
      <p className="text-xs text-slate-400 mb-4">Similar workload patterns for {resourceId}</p>

      {results.length === 0 ? (
        <p className="text-sm text-slate-400">
          No similar workloads found. Add more resources to enable pattern matching.
        </p>
      ) : (
        <div className="space-y-3">
          {results.map((r, i) => (
            <div key={i} className="border border-slate-200 rounded-lg p-3">
              <div className="flex items-center justify-between mb-1">
                <span className="text-sm font-medium text-slate-700">{r.matchedResourceId}</span>
                <span className="text-xs px-2 py-0.5 rounded-full bg-blue-50 text-blue-600 font-medium">
                  {(r.similarityScore * 100).toFixed(1)}% similar
                </span>
              </div>
              <div className="flex gap-4 text-xs text-slate-500">
                <span>CPU: {r.matchedAvgCpu.toFixed(1)}%</span>
                <span>Memory: {r.matchedAvgMemory.toFixed(1)}%</span>
                <span>Pattern: {r.matchedPattern}</span>
              </div>
              <div className="mt-1 text-xs font-medium text-slate-600">
                Recommended: {r.recommendedAction}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
