import { useState } from 'react';
import { MetricIngestRequest } from '../api';

interface Props {
  onSubmit: (data: MetricIngestRequest) => Promise<void>;
}

export default function IngestForm({ onSubmit }: Props) {
  const [form, setForm] = useState<MetricIngestRequest>({
    resourceId: 'web-server-01',
    resourceType: 'EC2',
    cpuUtilization: 45,
    memoryUtilization: 55,
    networkIn: 120,
    networkOut: 80,
    diskIoRead: 40,
    diskIoWrite: 25,
    activeConnections: 60,
    region: 'us-east-1',
    provider: 'aws',
  });
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await onSubmit(form);
    } finally {
      setSubmitting(false);
    }
  };

  const handleChange = (field: keyof MetricIngestRequest, value: string | number) => {
    setForm((prev) => ({ ...prev, [field]: value }));
  };

  return (
    <div className="bg-white rounded-lg border border-slate-200 shadow-sm p-6">
      <h3 className="text-sm font-semibold text-slate-700 mb-4">Ingest Metric</h3>
      <form onSubmit={handleSubmit} className="grid grid-cols-2 md:grid-cols-4 gap-3">
        <div>
          <label className="block text-xs text-slate-500 mb-1">Resource ID</label>
          <input
            type="text"
            value={form.resourceId}
            onChange={(e) => handleChange('resourceId', e.target.value)}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
            required
          />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Type</label>
          <select
            value={form.resourceType}
            onChange={(e) => handleChange('resourceType', e.target.value)}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm bg-white focus:outline-none focus:ring-2 focus:ring-slate-400"
          >
            <option>EC2</option>
            <option>ECS</option>
            <option>EKS</option>
            <option>Lambda</option>
            <option>RDS</option>
          </select>
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">CPU %</label>
          <input
            type="number"
            min="0"
            max="100"
            value={form.cpuUtilization}
            onChange={(e) => handleChange('cpuUtilization', Number(e.target.value))}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Memory %</label>
          <input
            type="number"
            min="0"
            max="100"
            value={form.memoryUtilization}
            onChange={(e) => handleChange('memoryUtilization', Number(e.target.value))}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Net In</label>
          <input
            type="number"
            min="0"
            value={form.networkIn}
            onChange={(e) => handleChange('networkIn', Number(e.target.value))}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Net Out</label>
          <input
            type="number"
            min="0"
            value={form.networkOut}
            onChange={(e) => handleChange('networkOut', Number(e.target.value))}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
          />
        </div>
        <div>
          <label className="block text-xs text-slate-500 mb-1">Connections</label>
          <input
            type="number"
            min="0"
            value={form.activeConnections}
            onChange={(e) => handleChange('activeConnections', Number(e.target.value))}
            className="w-full border border-slate-300 rounded-md px-2 py-1.5 text-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
          />
        </div>
        <div className="flex items-end">
          <button
            type="submit"
            disabled={submitting}
            className="w-full px-4 py-1.5 bg-slate-900 text-white rounded-md text-sm font-medium hover:bg-slate-800 disabled:opacity-50 transition-colors"
          >
            {submitting ? 'Sending...' : 'Send Metric'}
          </button>
        </div>
      </form>
    </div>
  );
}
