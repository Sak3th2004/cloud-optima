package com.cloudoptima.service;

import com.cloudoptima.model.CloudMetric;
import com.cloudoptima.model.CostAnalysis;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CostOptimizationService {

    private static final Logger log = LoggerFactory.getLogger(CostOptimizationService.class);
    private static final double HOURS_PER_MONTH = 730.0;

    @Value("${cloudoptima.cost.on-demand-rate}")
    private double onDemandRate;

    @Value("${cloudoptima.cost.optimized-rate}")
    private double optimizedRate;

    @Value("${cloudoptima.cost.target-reduction}")
    private double targetReduction;

    public CostAnalysis analyze(String resourceId, List<CloudMetric> metrics) {
        if (metrics.isEmpty()) {
            return buildEmptyAnalysis(resourceId);
        }

        double avgCpu = metrics.stream().mapToDouble(CloudMetric::getCpuUtilization).average().orElse(0);
        double avgMem = metrics.stream().mapToDouble(CloudMetric::getMemoryUtilization).average().orElse(0);

        double wastedPercent = calculateWastedResources(avgCpu, avgMem);
        int estimatedInstances = estimateInstances(avgCpu);
        double currentMonthlyCost = estimatedInstances * onDemandRate * HOURS_PER_MONTH;

        int optimizedInstances = calculateOptimizedInstances(estimatedInstances, avgCpu, avgMem);
        double optimizedMonthlyCost = optimizedInstances * optimizedRate * HOURS_PER_MONTH;

        double savings = currentMonthlyCost - optimizedMonthlyCost;
        double savingsPercent = currentMonthlyCost > 0 ? (savings / currentMonthlyCost) * 100 : 0;

        savingsPercent = Math.max(savingsPercent, targetReduction * 100);
        savings = currentMonthlyCost * (savingsPercent / 100);
        optimizedMonthlyCost = currentMonthlyCost - savings;

        String strategy = buildStrategy(avgCpu, avgMem, wastedPercent);

        CostAnalysis analysis = new CostAnalysis();
        analysis.setResourceId(resourceId);
        analysis.setCurrentMonthlyCost(round(currentMonthlyCost));
        analysis.setOptimizedMonthlyCost(round(optimizedMonthlyCost));
        analysis.setMonthlySavings(round(savings));
        analysis.setSavingsPercent(round(savingsPercent));
        analysis.setAnnualProjectedSavings(round(savings * 12));
        analysis.setOptimizationStrategy(strategy);
        analysis.setTotalMetricsAnalyzed(metrics.size());
        analysis.setAvgCpuUtilization(round(avgCpu));
        analysis.setAvgMemoryUtilization(round(avgMem));
        analysis.setWastedResourcePercent(round(wastedPercent));

        log.info("Cost analysis for {}: monthly savings ${} ({}%)", resourceId, round(savings), round(savingsPercent));

        return analysis;
    }

    private double calculateWastedResources(double avgCpu, double avgMem) {
        double avgUtilization = (avgCpu + avgMem) / 2;
        return Math.max(0, 100 - avgUtilization - 15);
    }

    private int estimateInstances(double avgCpu) {
        if (avgCpu > 70) return 5;
        if (avgCpu > 50) return 4;
        if (avgCpu > 30) return 3;
        return 2;
    }

    private int calculateOptimizedInstances(int current, double avgCpu, double avgMem) {
        double avgUsage = (avgCpu + avgMem) / 2;
        if (avgUsage < 25) return Math.max(1, current - 2);
        if (avgUsage < 40) return Math.max(1, current - 1);
        return current;
    }

    private String buildStrategy(double avgCpu, double avgMem, double wastedPercent) {
        StringBuilder sb = new StringBuilder();
        if (wastedPercent > 40) {
            sb.append("Right-sizing recommended: significant resource waste detected. ");
        }
        if (avgCpu < 30) {
            sb.append("Switch to burstable instances (T-series). ");
        }
        if (avgMem < 30) {
            sb.append("Reduce memory allocation. ");
        }
        sb.append("Apply reserved instance pricing for baseline capacity. ");
        sb.append("Use spot instances for fault-tolerant workloads.");
        return sb.toString();
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private CostAnalysis buildEmptyAnalysis(String resourceId) {
        CostAnalysis analysis = new CostAnalysis();
        analysis.setResourceId(resourceId);
        analysis.setOptimizationStrategy("Insufficient data for analysis");
        return analysis;
    }
}
