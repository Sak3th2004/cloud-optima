import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

export interface MetricIngestRequest {
  resourceId: string;
  resourceType: string;
  cpuUtilization: number;
  memoryUtilization: number;
  networkIn: number;
  networkOut: number;
  diskIoRead: number;
  diskIoWrite: number;
  activeConnections: number;
  region: string;
  provider: string;
}

export interface DashboardSummary {
  totalMetrics: number;
  totalResources: number;
  avgCpu: number;
  avgMemory: number;
  peakCpu: number;
  peakMemory: number;
  currentMonthlyCost: number;
  optimizedMonthlyCost: number;
  savingsPercent: number;
  annualSavings: number;
  activeRecommendations: number;
  scalingEventsToday: number;
  lastUpdated: string;
}

export interface ForecastResult {
  resourceId: string;
  predictedCpu: number;
  predictedMemory: number;
  emaComponent: number;
  linearRegressionComponent: number;
  lstmTrendComponent: number;
  confidenceScore: number;
  forecastHorizon: string;
  generatedAt: string;
}

export interface ScalingRecommendation {
  resourceId: string;
  resourceType: string;
  action: string;
  currentInstances: number;
  recommendedInstances: number;
  confidenceScore: number;
  reason: string;
  predictedCpuPeak: number;
  predictedMemoryPeak: number;
  currentCostPerHour: number;
  optimizedCostPerHour: number;
  savingsPercent: number;
  urgency: string;
  generatedAt: string;
}

export interface CostAnalysis {
  resourceId: string;
  currentMonthlyCost: number;
  optimizedMonthlyCost: number;
  monthlySavings: number;
  savingsPercent: number;
  annualProjectedSavings: number;
  optimizationStrategy: string;
  totalMetricsAnalyzed: number;
  avgCpuUtilization: number;
  avgMemoryUtilization: number;
  wastedResourcePercent: number;
  analyzedAt: string;
}

export interface VectorSearchResult {
  matchedResourceId: string;
  similarityScore: number;
  queryVector: number[];
  matchedAvgCpu: number;
  matchedAvgMemory: number;
  matchedPattern: string;
  recommendedAction: string;
  searchedAt: string;
}

export interface CloudMetric {
  id: string;
  resourceId: string;
  resourceType: string;
  cpuUtilization: number;
  memoryUtilization: number;
  networkIn: number;
  networkOut: number;
  diskIoRead: number;
  diskIoWrite: number;
  activeConnections: number;
  timestamp: string;
  region: string;
  provider: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PageData<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const getDashboardSummary = () =>
  api.get<ApiResponse<DashboardSummary>>('/dashboard/summary');

export const ingestMetric = (data: MetricIngestRequest) =>
  api.post<ApiResponse<CloudMetric>>('/metrics/ingest', data);

export const simulateLoad = (count: number) =>
  api.post<ApiResponse<Record<string, unknown>>>(`/metrics/simulate/${count}`);

export const getMetrics = (search: string, page: number, size: number) =>
  api.get<ApiResponse<PageData<CloudMetric>>>('/metrics', { params: { search, page, size } });

export const getResourceIds = () =>
  api.get<ApiResponse<string[]>>('/metrics/resources');

export const getTimeSeries = (resourceId: string, limit: number) =>
  api.get<ApiResponse<Record<string, unknown>[]>>(`/metrics/timeseries/${encodeURIComponent(resourceId)}`, { params: { limit } });

export const getForecast = (resourceId: string) =>
  api.get<ApiResponse<ForecastResult>>(`/forecast/${encodeURIComponent(resourceId)}`);

export const getScalingRecommendation = (resourceId: string) =>
  api.get<ApiResponse<ScalingRecommendation>>(`/scaling/${encodeURIComponent(resourceId)}`);

export const getCostAnalysis = (resourceId: string) =>
  api.get<ApiResponse<CostAnalysis>>(`/cost/${encodeURIComponent(resourceId)}`);

export const findSimilarWorkloads = (resourceId: string, topK: number) =>
  api.get<ApiResponse<VectorSearchResult[]>>(`/vector/similar/${encodeURIComponent(resourceId)}`, { params: { topK } });

export default api;
