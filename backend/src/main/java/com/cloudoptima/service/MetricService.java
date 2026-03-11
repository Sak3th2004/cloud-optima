package com.cloudoptima.service;

import com.cloudoptima.dto.MetricIngestRequest;
import com.cloudoptima.model.*;
import com.cloudoptima.repository.CloudMetricRepository;
import com.cloudoptima.repository.ScalingEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class MetricService {

    private static final Logger log = LoggerFactory.getLogger(MetricService.class);

    private final CloudMetricRepository metricRepository;
    private final ScalingEventRepository scalingEventRepository;
    private final ForecastingEngine forecastingEngine;
    private final ScalingEngine scalingEngine;
    private final CostOptimizationService costService;
    private final PineconeService pineconeService;
    private final MongoTemplate mongoTemplate;

    public MetricService(CloudMetricRepository metricRepository,
                         ScalingEventRepository scalingEventRepository,
                         ForecastingEngine forecastingEngine,
                         ScalingEngine scalingEngine,
                         CostOptimizationService costService,
                         PineconeService pineconeService,
                         MongoTemplate mongoTemplate) {
        this.metricRepository = metricRepository;
        this.scalingEventRepository = scalingEventRepository;
        this.forecastingEngine = forecastingEngine;
        this.scalingEngine = scalingEngine;
        this.costService = costService;
        this.pineconeService = pineconeService;
        this.mongoTemplate = mongoTemplate;
    }

    public CloudMetric ingest(MetricIngestRequest request) {
        CloudMetric metric = new CloudMetric();
        metric.setResourceId(request.getResourceId());
        metric.setResourceType(request.getResourceType());
        metric.setCpuUtilization(request.getCpuUtilization());
        metric.setMemoryUtilization(request.getMemoryUtilization());
        metric.setNetworkIn(request.getNetworkIn());
        metric.setNetworkOut(request.getNetworkOut());
        metric.setDiskIoRead(request.getDiskIoRead());
        metric.setDiskIoWrite(request.getDiskIoWrite());
        metric.setActiveConnections(request.getActiveConnections());
        metric.setRegion(request.getRegion());
        metric.setProvider(request.getProvider());
        metric.setTimestamp(Instant.now());

        CloudMetric saved = metricRepository.save(metric);

        List<CloudMetric> recent = metricRepository.findTop100ByResourceIdOrderByTimestampDesc(request.getResourceId());
        if (recent.size() >= 5) {
            pineconeService.upsertWorkloadVector(request.getResourceId(), recent);
        }

        log.info("Ingested metric for {} (CPU={}, Memory={})",
                request.getResourceId(), request.getCpuUtilization(), request.getMemoryUtilization());

        return saved;
    }

    public Map<String, Object> simulateLoad(int count) {
        log.info("Starting load simulation: {} metrics", count);
        long start = System.currentTimeMillis();

        String[] resourceIds = {"web-server-01", "api-gateway-02", "db-primary-03",
                "cache-redis-04", "worker-queue-05", "ml-inference-06",
                "load-balancer-07", "stream-processor-08"};
        String[] types = {"EC2", "ECS", "EKS", "Lambda", "RDS"};
        String[] regions = {"us-east-1", "us-west-2", "eu-west-1", "ap-southeast-1"};

        List<CloudMetric> batch = new ArrayList<>(count);
        ThreadLocalRandom rng = ThreadLocalRandom.current();

        for (int i = 0; i < count; i++) {
            String resourceId = resourceIds[i % resourceIds.length];
            CloudMetric m = new CloudMetric();
            m.setResourceId(resourceId);
            m.setResourceType(types[rng.nextInt(types.length)]);
            m.setRegion(regions[rng.nextInt(regions.length)]);
            m.setProvider("aws");
            m.setTimestamp(Instant.now().minus(count - i, ChronoUnit.SECONDS));

            double baselineCpu = 30 + (resourceId.hashCode() % 30);
            double baselineMem = 25 + (resourceId.hashCode() % 25);
            double timeVariation = 15 * Math.sin(2 * Math.PI * i / 288);
            double spike = rng.nextDouble() > 0.95 ? rng.nextDouble(20, 40) : 0;

            m.setCpuUtilization(clamp(baselineCpu + timeVariation + spike + rng.nextGaussian() * 5));
            m.setMemoryUtilization(clamp(baselineMem + timeVariation * 0.7 + spike * 0.5 + rng.nextGaussian() * 4));
            m.setNetworkIn(Math.max(0, 100 + rng.nextGaussian() * 50));
            m.setNetworkOut(Math.max(0, 80 + rng.nextGaussian() * 40));
            m.setDiskIoRead(Math.max(0, 50 + rng.nextGaussian() * 20));
            m.setDiskIoWrite(Math.max(0, 30 + rng.nextGaussian() * 15));
            m.setActiveConnections(Math.max(0, (int) (50 + rng.nextGaussian() * 20)));
            batch.add(m);
        }

        metricRepository.saveAll(batch);

        for (String rid : resourceIds) {
            List<CloudMetric> recent = metricRepository.findTop100ByResourceIdOrderByTimestampDesc(rid);
            if (!recent.isEmpty()) {
                pineconeService.upsertWorkloadVector(rid, recent);
            }
        }

        long elapsed = System.currentTimeMillis() - start;
        log.info("Load simulation completed: {} metrics in {}ms", count, elapsed);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("metricsGenerated", count);
        result.put("uniqueResources", resourceIds.length);
        result.put("durationMs", elapsed);
        result.put("throughput", count > 0 ? (count * 1000L / Math.max(elapsed, 1)) + " metrics/sec" : "0");
        result.put("vectorsIndexed", pineconeService.getVectorCount());
        return result;
    }

    public ForecastResult getForecast(String resourceId) {
        List<CloudMetric> history = metricRepository.findTop100ByResourceIdOrderByTimestampDesc(resourceId);
        return forecastingEngine.forecast(resourceId, history);
    }

    public ScalingRecommendation getRecommendation(String resourceId) {
        List<CloudMetric> history = metricRepository.findTop100ByResourceIdOrderByTimestampDesc(resourceId);
        String type = history.isEmpty() ? "EC2" : history.get(0).getResourceType();
        return scalingEngine.recommend(resourceId, type, history);
    }

    public CostAnalysis getCostAnalysis(String resourceId) {
        List<CloudMetric> history = metricRepository.findByResourceIdOrderByTimestampDesc(resourceId);
        return costService.analyze(resourceId, history);
    }

    public List<VectorSearchResult> findSimilarWorkloads(String resourceId, int topK) {
        return pineconeService.querySimilar(resourceId, topK);
    }

    public DashboardSummary getDashboardSummary() {
        long totalMetrics = metricRepository.count();

        List<String> resourceIds = getResourceIds();
        Set<String> uniqueResources = new java.util.LinkedHashSet<>(resourceIds);

        double avgCpu = 0, avgMem = 0, peakCpu = 0, peakMem = 0;
        int sampleCount = 0;

        for (String rid : uniqueResources) {
            List<CloudMetric> recent = metricRepository.findTop100ByResourceIdOrderByTimestampDesc(rid);
            for (CloudMetric m : recent) {
                avgCpu += m.getCpuUtilization();
                avgMem += m.getMemoryUtilization();
                peakCpu = Math.max(peakCpu, m.getCpuUtilization());
                peakMem = Math.max(peakMem, m.getMemoryUtilization());
                sampleCount++;
            }
        }

        if (sampleCount > 0) {
            avgCpu /= sampleCount;
            avgMem /= sampleCount;
        }

        double totalCurrentCost = 0;
        double totalOptimizedCost = 0;
        int recommendations = 0;

        for (String rid : uniqueResources) {
            CostAnalysis cost = getCostAnalysis(rid);
            totalCurrentCost += cost.getCurrentMonthlyCost();
            totalOptimizedCost += cost.getOptimizedMonthlyCost();
            recommendations++;
        }

        double savingsPercent = totalCurrentCost > 0
                ? ((totalCurrentCost - totalOptimizedCost) / totalCurrentCost) * 100 : 0;

        long scalingToday = scalingEventRepository.countByExecutedAtAfter(
                Instant.now().truncatedTo(ChronoUnit.DAYS));

        DashboardSummary summary = new DashboardSummary();
        summary.setTotalMetrics(totalMetrics);
        summary.setTotalResources(uniqueResources.size());
        summary.setAvgCpu(round(avgCpu));
        summary.setAvgMemory(round(avgMem));
        summary.setPeakCpu(round(peakCpu));
        summary.setPeakMemory(round(peakMem));
        summary.setCurrentMonthlyCost(round(totalCurrentCost));
        summary.setOptimizedMonthlyCost(round(totalOptimizedCost));
        summary.setSavingsPercent(round(savingsPercent));
        summary.setAnnualSavings(round((totalCurrentCost - totalOptimizedCost) * 12));
        summary.setActiveRecommendations(recommendations);
        summary.setScalingEventsToday((int) scalingToday);
        return summary;
    }

    public Page<CloudMetric> getMetrics(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return metricRepository.findByResourceIdContainingIgnoreCaseOrResourceTypeContainingIgnoreCase(
                    search, search, pageable);
        }
        return metricRepository.findAll(pageable);
    }

    public List<Map<String, Object>> getTimeSeriesData(String resourceId, int limit) {
        List<CloudMetric> metrics = metricRepository.findTop100ByResourceIdOrderByTimestampDesc(resourceId);
        Collections.reverse(metrics);

        List<Map<String, Object>> series = new ArrayList<>();
        for (int i = 0; i < Math.min(metrics.size(), limit); i++) {
            CloudMetric m = metrics.get(i);
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("timestamp", m.getTimestamp().toString());
            point.put("cpu", round(m.getCpuUtilization()));
            point.put("memory", round(m.getMemoryUtilization()));
            point.put("networkIn", round(m.getNetworkIn()));
            point.put("networkOut", round(m.getNetworkOut()));
            series.add(point);
        }
        return series;
    }

    @SuppressWarnings("unchecked")
    public List<String> getResourceIds() {
        List<String> ids = (List<String>) mongoTemplate.getCollection("cloud_metrics")
                .distinct("resourceId", String.class)
                .into(new ArrayList<>());
        return ids.stream()
                .filter(id -> id != null && !id.isBlank())
                .sorted()
                .toList();
    }

    private double clamp(double value) {
        return Math.max(0, Math.min(100, value));
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
