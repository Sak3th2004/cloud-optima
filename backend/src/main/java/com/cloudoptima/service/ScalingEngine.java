package com.cloudoptima.service;

import com.cloudoptima.model.CloudMetric;
import com.cloudoptima.model.ForecastResult;
import com.cloudoptima.model.ScalingRecommendation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ScalingEngine {

    private static final Logger log = LoggerFactory.getLogger(ScalingEngine.class);

    @Value("${cloudoptima.cost.on-demand-rate}")
    private double onDemandRate;

    @Value("${cloudoptima.cost.optimized-rate}")
    private double optimizedRate;

    private final ForecastingEngine forecastingEngine;

    public ScalingEngine(ForecastingEngine forecastingEngine) {
        this.forecastingEngine = forecastingEngine;
    }

    public ScalingRecommendation recommend(String resourceId, String resourceType, List<CloudMetric> history) {
        ForecastResult forecast = forecastingEngine.forecast(resourceId, history);

        double predictedCpu = forecast.getPredictedCpu();
        double predictedMem = forecast.getPredictedMemory();

        int currentInstances = estimateCurrentInstances(history);
        int recommendedInstances = calculateOptimalInstances(predictedCpu, predictedMem, currentInstances);

        String action = determineAction(currentInstances, recommendedInstances, predictedCpu, predictedMem);
        String reason = buildReason(action, predictedCpu, predictedMem, forecast.getConfidenceScore());
        String urgency = determineUrgency(predictedCpu, predictedMem);

        double currentCost = currentInstances * onDemandRate;
        double optimizedCost = recommendedInstances * optimizedRate;
        double savings = currentCost > 0 ? ((currentCost - optimizedCost) / currentCost) * 100 : 0;

        ScalingRecommendation rec = new ScalingRecommendation();
        rec.setResourceId(resourceId);
        rec.setResourceType(resourceType);
        rec.setAction(action);
        rec.setCurrentInstances(currentInstances);
        rec.setRecommendedInstances(recommendedInstances);
        rec.setConfidenceScore(forecast.getConfidenceScore());
        rec.setReason(reason);
        rec.setPredictedCpuPeak(predictedCpu);
        rec.setPredictedMemoryPeak(predictedMem);
        rec.setCurrentCostPerHour(round(currentCost));
        rec.setOptimizedCostPerHour(round(optimizedCost));
        rec.setSavingsPercent(round(savings));
        rec.setUrgency(urgency);

        log.info("Recommendation for {}: {} (current={}, recommended={}, savings={}%)",
                resourceId, action, currentInstances, recommendedInstances, round(savings));

        return rec;
    }

    private int estimateCurrentInstances(List<CloudMetric> history) {
        if (history.isEmpty()) return 2;
        double avgCpu = history.stream().mapToDouble(CloudMetric::getCpuUtilization).average().orElse(50);
        if (avgCpu > 70) return 5;
        if (avgCpu > 50) return 4;
        if (avgCpu > 30) return 3;
        return 2;
    }

    private int calculateOptimalInstances(double predictedCpu, double predictedMem, int current) {
        double peakUsage = Math.max(predictedCpu, predictedMem);

        if (peakUsage > 85) return Math.max(current + 2, 4);
        if (peakUsage > 70) return Math.max(current + 1, 3);
        if (peakUsage > 50) return Math.max(current, 2);
        if (peakUsage > 30) return Math.max(current - 1, 1);
        return Math.max(current - 2, 1);
    }

    private String determineAction(int current, int recommended, double cpu, double mem) {
        if (recommended > current) return "SCALE_UP";
        if (recommended < current) return "SCALE_DOWN";
        if (cpu > 75 || mem > 75) return "OPTIMIZE";
        return "MAINTAIN";
    }

    private String buildReason(String action, double cpu, double mem, double confidence) {
        return switch (action) {
            case "SCALE_UP" -> String.format(
                    "Predicted peak CPU %.1f%% and memory %.1f%% exceed thresholds. Scale up recommended with %.0f%% confidence.",
                    cpu, mem, confidence);
            case "SCALE_DOWN" -> String.format(
                    "Resource underutilized with predicted CPU %.1f%% and memory %.1f%%. Safe to scale down with %.0f%% confidence.",
                    cpu, mem, confidence);
            case "OPTIMIZE" -> String.format(
                    "Moderate load detected (CPU %.1f%%, memory %.1f%%). Recommend instance type optimization.",
                    cpu, mem);
            default -> String.format(
                    "Current allocation matches predicted workload (CPU %.1f%%, memory %.1f%%). No changes needed.",
                    cpu, mem);
        };
    }

    private String determineUrgency(double cpu, double mem) {
        double peak = Math.max(cpu, mem);
        if (peak > 90) return "CRITICAL";
        if (peak > 75) return "HIGH";
        if (peak > 50) return "MEDIUM";
        return "LOW";
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
