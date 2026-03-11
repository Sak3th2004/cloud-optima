import { ScalingRecommendation } from '../api';

interface Props {
  scaling: ScalingRecommendation | null;
}

const urgencyColors: Record<string, string> = {
  CRITICAL: 'bg-red-100 text-red-700',
  HIGH: 'bg-orange-100 text-orange-700',
  MEDIUM: 'bg-yellow-100 text-yellow-700',
  LOW: 'bg-green-100 text-green-700',
};

const actionColors: Record<string, string> = {
  SCALE_UP: 'bg-red-50 text-red-700 border-red-200',
  SCALE_DOWN: 'bg-green-50 text-green-700 border-green-200',
  OPTIMIZE: 'bg-blue-50 text-blue-700 border-blue-200',
  MAINTAIN: 'bg-slate-50 text-slate-700 border-slate-200',
};

export default function ScalingPanel({ scaling }: Props) {
  if (!scaling) {
    return (
      <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
        <h3 className="text-sm font-semibold text-slate-700 mb-2">Scaling Recommendation</h3>
        <p className="text-sm text-slate-400">No recommendation available.</p>
      </div>
    );
  }

  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <div className="flex items-center justify-between mb-4">
        <h3 className="text-sm font-semibold text-slate-700">Scaling Recommendation</h3>
        <span className={`text-xs font-medium px-2 py-1 rounded-full ${urgencyColors[scaling.urgency] || 'bg-slate-100 text-slate-600'}`}>
          {scaling.urgency}
        </span>
      </div>

      <div className={`rounded-lg border p-3 mb-3 ${actionColors[scaling.action] || ''}`}>
        <div className="flex items-center justify-between">
          <span className="text-sm font-semibold">{scaling.action}</span>
          <span className="text-xs">Confidence: {scaling.confidenceScore}%</span>
        </div>
      </div>

      <div className="space-y-2 text-sm">
        <div className="flex justify-between">
          <span className="text-slate-500">Current Instances</span>
          <span className="font-medium">{scaling.currentInstances}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-slate-500">Recommended</span>
          <span className="font-medium">{scaling.recommendedInstances}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-slate-500">Cost/Hour (Current)</span>
          <span className="font-medium">${scaling.currentCostPerHour}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-slate-500">Cost/Hour (Optimized)</span>
          <span className="font-medium">${scaling.optimizedCostPerHour}</span>
        </div>
        <div className="flex justify-between">
          <span className="text-slate-500">Savings</span>
          <span className="font-medium text-green-600">{scaling.savingsPercent}%</span>
        </div>
      </div>

      <p className="mt-3 text-xs text-slate-500">{scaling.reason}</p>
    </div>
  );
}
