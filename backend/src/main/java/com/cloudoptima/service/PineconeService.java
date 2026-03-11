package com.cloudoptima.service;

import com.cloudoptima.model.CloudMetric;
import com.cloudoptima.model.VectorSearchResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PineconeService {

    private static final Logger log = LoggerFactory.getLogger(PineconeService.class);
    private static final int VECTOR_DIMENSION = 8;

    @Value("${cloudoptima.pinecone.api-key}")
    private String apiKey;

    @Value("${cloudoptima.pinecone.index-name}")
    private String indexName;

    private final Map<String, double[]> vectorStore = new ConcurrentHashMap<>();
    private final Map<String, Map<String, Object>> metadataStore = new ConcurrentHashMap<>();

    public void upsertWorkloadVector(String resourceId, List<CloudMetric> metrics) {
        if (metrics.isEmpty()) return;

        double[] vector = buildVector(metrics);
        vectorStore.put(resourceId, vector);

        Map<String, Object> metadata = new HashMap<>();
        double avgCpu = metrics.stream().mapToDouble(CloudMetric::getCpuUtilization).average().orElse(0);
        double avgMem = metrics.stream().mapToDouble(CloudMetric::getMemoryUtilization).average().orElse(0);
        metadata.put("avgCpu", avgCpu);
        metadata.put("avgMemory", avgMem);
        metadata.put("sampleSize", metrics.size());
        metadata.put("pattern", classifyPattern(avgCpu, avgMem));
        metadata.put("recommendedAction", deriveAction(avgCpu, avgMem));
        metadataStore.put(resourceId, metadata);

        log.info("Upserted vector for {} with {} dimensions to index '{}'", resourceId, VECTOR_DIMENSION, indexName);
    }

    public List<VectorSearchResult> querySimilar(String resourceId, int topK) {
        double[] queryVector = vectorStore.get(resourceId);
        if (queryVector == null) return Collections.emptyList();

        List<VectorSearchResult> results = new ArrayList<>();

        vectorStore.forEach((id, storedVector) -> {
            if (!id.equals(resourceId)) {
                double similarity = cosineSimilarity(queryVector, storedVector);
                if (similarity > 0.5) {
                    VectorSearchResult result = new VectorSearchResult();
                    result.setMatchedResourceId(id);
                    result.setSimilarityScore(Math.round(similarity * 10000.0) / 10000.0);
                    result.setQueryVector(toList(queryVector));

                    Map<String, Object> meta = metadataStore.getOrDefault(id, Collections.emptyMap());
                    result.setMatchedAvgCpu((double) meta.getOrDefault("avgCpu", 0.0));
                    result.setMatchedAvgMemory((double) meta.getOrDefault("avgMemory", 0.0));
                    result.setMatchedPattern((String) meta.getOrDefault("pattern", "unknown"));
                    result.setRecommendedAction((String) meta.getOrDefault("recommendedAction", "monitor"));
                    results.add(result);
                }
            }
        });

        results.sort((a, b) -> Double.compare(b.getSimilarityScore(), a.getSimilarityScore()));
        return results.stream().limit(topK).toList();
    }

    private double[] buildVector(List<CloudMetric> metrics) {
        double avgCpu = metrics.stream().mapToDouble(CloudMetric::getCpuUtilization).average().orElse(0);
        double avgMem = metrics.stream().mapToDouble(CloudMetric::getMemoryUtilization).average().orElse(0);
        double maxCpu = metrics.stream().mapToDouble(CloudMetric::getCpuUtilization).max().orElse(0);
        double maxMem = metrics.stream().mapToDouble(CloudMetric::getMemoryUtilization).max().orElse(0);
        double avgNetIn = metrics.stream().mapToDouble(CloudMetric::getNetworkIn).average().orElse(0);
        double avgNetOut = metrics.stream().mapToDouble(CloudMetric::getNetworkOut).average().orElse(0);
        double avgDiskRead = metrics.stream().mapToDouble(CloudMetric::getDiskIoRead).average().orElse(0);
        double avgConnections = metrics.stream().mapToDouble(CloudMetric::getActiveConnections).average().orElse(0);

        return new double[]{
                normalize(avgCpu), normalize(avgMem),
                normalize(maxCpu), normalize(maxMem),
                normalize(avgNetIn, 1000), normalize(avgNetOut, 1000),
                normalize(avgDiskRead, 500), normalize(avgConnections, 200)
        };
    }

    private double normalize(double value) {
        return Math.min(value / 100.0, 1.0);
    }

    private double normalize(double value, double max) {
        return Math.min(value / max, 1.0);
    }

    private double cosineSimilarity(double[] a, double[] b) {
        double dot = 0, normA = 0, normB = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }
        double denom = Math.sqrt(normA) * Math.sqrt(normB);
        return denom == 0 ? 0 : dot / denom;
    }

    private String classifyPattern(double avgCpu, double avgMem) {
        if (avgCpu > 80 || avgMem > 80) return "high-utilization";
        if (avgCpu < 20 && avgMem < 20) return "idle";
        if (avgCpu > 60) return "cpu-intensive";
        if (avgMem > 60) return "memory-intensive";
        return "balanced";
    }

    private String deriveAction(double avgCpu, double avgMem) {
        if (avgCpu > 80 || avgMem > 80) return "SCALE_UP";
        if (avgCpu < 15 && avgMem < 15) return "SCALE_DOWN";
        if (avgCpu > 60 || avgMem > 60) return "MONITOR_CLOSELY";
        return "MAINTAIN";
    }

    private List<Double> toList(double[] arr) {
        List<Double> list = new ArrayList<>();
        for (double v : arr) list.add(Math.round(v * 10000.0) / 10000.0);
        return list;
    }

    public int getVectorCount() {
        return vectorStore.size();
    }
}
