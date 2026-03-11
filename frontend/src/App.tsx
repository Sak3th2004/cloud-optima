import { useState, useEffect, useCallback } from 'react';
import {
  getDashboardSummary,
  getResourceIds,
  getTimeSeries,
  getForecast,
  getScalingRecommendation,
  getCostAnalysis,
  findSimilarWorkloads,
  ingestMetric,
  simulateLoad,
  getMetrics,
  DashboardSummary,
  ForecastResult,
  ScalingRecommendation,
  CostAnalysis,
  VectorSearchResult,
  CloudMetric,
  PageData,
} from './api';
import SummaryCards from './components/SummaryCards';
import TimeSeriesChart from './components/TimeSeriesChart';
import ForecastPanel from './components/ForecastPanel';
import ScalingPanel from './components/ScalingPanel';
import CostPanel from './components/CostPanel';
import VectorPanel from './components/VectorPanel';
import IngestForm from './components/IngestForm';
import MetricsTable from './components/MetricsTable';

export default function App() {
  const [summary, setSummary] = useState<DashboardSummary | null>(null);
  const [resources, setResources] = useState<string[]>([]);
  const [selectedResource, setSelectedResource] = useState('');
  const [timeSeries, setTimeSeries] = useState<Record<string, unknown>[]>([]);
  const [forecast, setForecast] = useState<ForecastResult | null>(null);
  const [scaling, setScaling] = useState<ScalingRecommendation | null>(null);
  const [cost, setCost] = useState<CostAnalysis | null>(null);
  const [similar, setSimilar] = useState<VectorSearchResult[]>([]);
  const [metrics, setMetrics] = useState<PageData<CloudMetric> | null>(null);
  const [metricsSearch, setMetricsSearch] = useState('');
  const [metricsPage, setMetricsPage] = useState(0);
  const [simulating, setSimulating] = useState(false);
  const [activeTab, setActiveTab] = useState<'dashboard' | 'metrics'>('dashboard');
  const [toast, setToast] = useState<{ message: string; type: 'success' | 'error' } | null>(null);

  const showToast = (message: string, type: 'success' | 'error' = 'success') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 3000);
  };

  const refreshSummary = useCallback(async () => {
    try {
      const res = await getDashboardSummary();
      setSummary(res.data.data);
    } catch {}
  }, []);

  const refreshResources = useCallback(async () => {
    try {
      const res = await getResourceIds();
      setResources(res.data.data || []);
    } catch {}
  }, []);

  const refreshResourceData = useCallback(async (rid: string) => {
    if (!rid) return;
    try {
      const [ts, fc, sc, co, sim] = await Promise.all([
        getTimeSeries(rid, 50),
        getForecast(rid),
        getScalingRecommendation(rid),
        getCostAnalysis(rid),
        findSimilarWorkloads(rid, 5),
      ]);
      setTimeSeries(ts.data.data || []);
      setForecast(fc.data.data);
      setScaling(sc.data.data);
      setCost(co.data.data);
      setSimilar(sim.data.data || []);
    } catch {}
  }, []);

  const refreshMetrics = useCallback(async () => {
    try {
      const res = await getMetrics(metricsSearch, metricsPage, 15);
      setMetrics(res.data.data);
    } catch {}
  }, [metricsSearch, metricsPage]);

  useEffect(() => {
    refreshSummary();
    refreshResources();
  }, [refreshSummary, refreshResources]);

  useEffect(() => {
    if (selectedResource) refreshResourceData(selectedResource);
  }, [selectedResource, refreshResourceData]);

  useEffect(() => {
    if (activeTab === 'metrics') refreshMetrics();
  }, [activeTab, refreshMetrics]);

  useEffect(() => {
    const interval = setInterval(() => {
      refreshSummary();
      if (selectedResource) refreshResourceData(selectedResource);
    }, 10000);
    return () => clearInterval(interval);
  }, [selectedResource, refreshSummary, refreshResourceData]);

  const handleSimulate = async () => {
    setSimulating(true);
    try {
      await simulateLoad(10000);
      showToast('10,000 metrics simulated successfully!');
      await refreshSummary();
      await refreshResources();
      if (selectedResource) await refreshResourceData(selectedResource);
    } catch {
      showToast('Simulation failed', 'error');
    } finally {
      setSimulating(false);
    }
  };

  const handleIngest = async (data: Parameters<typeof ingestMetric>[0]) => {
    try {
      await ingestMetric(data);
      showToast(`Metric ingested for ${data.resourceId} (CPU: ${data.cpuUtilization}%, Mem: ${data.memoryUtilization}%)`);
      await refreshSummary();
      await refreshResources();
      setSelectedResource(data.resourceId);
      await refreshResourceData(data.resourceId);
    } catch {
      showToast('Failed to ingest metric', 'error');
    }
  };

  useEffect(() => {
    if (resources.length > 0 && !selectedResource) {
      setSelectedResource(resources[0]);
    }
  }, [resources, selectedResource]);

  return (
    <div className="min-h-screen bg-slate-50">
      {toast && (
        <div className={`fixed top-4 right-4 z-50 px-4 py-3 rounded-lg shadow-lg text-sm font-medium transition-all ${
          toast.type === 'success' ? 'bg-green-600 text-white' : 'bg-red-600 text-white'
        }`}>
          {toast.message}
        </div>
      )}

      <header className="bg-white border-b border-slate-200 shadow-sm">
        <div className="max-w-7xl mx-auto px-4 py-4 flex items-center justify-between">
          <div>
            <h1 className="text-2xl font-bold text-slate-900">CloudOptima</h1>
            <p className="text-sm text-slate-500">AI-Enhanced Cloud Resource Optimizer</p>
          </div>
          <div className="flex items-center gap-3">
            <button
              onClick={handleSimulate}
              disabled={simulating}
              className="px-4 py-2 bg-slate-900 text-white rounded-lg text-sm font-medium hover:bg-slate-800 disabled:opacity-50 disabled:cursor-not-allowed transition-colors"
            >
              {simulating ? 'Simulating...' : 'Simulate 10k Metrics'}
            </button>
          </div>
        </div>
      </header>

      <div className="max-w-7xl mx-auto px-4 py-4">
        <div className="flex gap-1 mb-6 bg-white rounded-lg p-1 shadow-sm border border-slate-200 w-fit">
          <button
            onClick={() => setActiveTab('dashboard')}
            className={`px-4 py-2 rounded-md text-sm font-medium transition-colors ${
              activeTab === 'dashboard'
                ? 'bg-slate-900 text-white'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            Dashboard
          </button>
          <button
            onClick={() => setActiveTab('metrics')}
            className={`px-4 py-2 rounded-md text-sm font-medium transition-colors ${
              activeTab === 'metrics'
                ? 'bg-slate-900 text-white'
                : 'text-slate-600 hover:text-slate-900'
            }`}
          >
            Metrics History
          </button>
        </div>

        {activeTab === 'dashboard' && (
          <>
            <SummaryCards summary={summary} />

            <div className="mt-6 mb-4">
              <label className="block text-sm font-medium text-slate-700 mb-1">
                Select Resource
              </label>
              <select
                value={selectedResource || ''}
                onChange={(e) => setSelectedResource(e.target.value)}
                className="block w-full max-w-xs border border-slate-300 rounded-lg px-3 py-2 text-sm bg-white shadow-sm focus:outline-none focus:ring-2 focus:ring-slate-400"
              >
                <option value="">Select a resource</option>
                {resources.map((r) => (
                  <option key={r} value={r}>{r}</option>
                ))}
              </select>
            </div>

            {selectedResource && (
              <>
                <TimeSeriesChart data={timeSeries} resourceId={selectedResource} />

                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
                  <ForecastPanel forecast={forecast} />
                  <ScalingPanel scaling={scaling} />
                </div>

                <div className="grid grid-cols-1 lg:grid-cols-2 gap-6 mt-6">
                  <CostPanel cost={cost} />
                  <VectorPanel results={similar} resourceId={selectedResource} />
                </div>
              </>
            )}

            <div className="mt-6">
              <IngestForm onSubmit={handleIngest} />
            </div>
          </>
        )}

        {activeTab === 'metrics' && (
          <MetricsTable
            data={metrics}
            search={metricsSearch}
            onSearchChange={setMetricsSearch}
            page={metricsPage}
            onPageChange={setMetricsPage}
          />
        )}
      </div>
    </div>
  );
}
