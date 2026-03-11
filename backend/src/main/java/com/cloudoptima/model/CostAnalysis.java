package com.cloudoptima.model;

import java.time.Instant;

public class CostAnalysis {

    private String resourceId;
    private double currentMonthlyCost;
    private double optimizedMonthlyCost;
    private double monthlySavings;
    private double savingsPercent;
    private double annualProjectedSavings;
    private String optimizationStrategy;
    private int totalMetricsAnalyzed;
    private double avgCpuUtilization;
    private double avgMemoryUtilization;
    private double wastedResourcePercent;
    private Instant analyzedAt;

    public CostAnalysis() {
        this.analyzedAt = Instant.now();
    }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public double getCurrentMonthlyCost() { return currentMonthlyCost; }
    public void setCurrentMonthlyCost(double currentMonthlyCost) { this.currentMonthlyCost = currentMonthlyCost; }

    public double getOptimizedMonthlyCost() { return optimizedMonthlyCost; }
    public void setOptimizedMonthlyCost(double optimizedMonthlyCost) { this.optimizedMonthlyCost = optimizedMonthlyCost; }

    public double getMonthlySavings() { return monthlySavings; }
    public void setMonthlySavings(double monthlySavings) { this.monthlySavings = monthlySavings; }

    public double getSavingsPercent() { return savingsPercent; }
    public void setSavingsPercent(double savingsPercent) { this.savingsPercent = savingsPercent; }

    public double getAnnualProjectedSavings() { return annualProjectedSavings; }
    public void setAnnualProjectedSavings(double annualProjectedSavings) { this.annualProjectedSavings = annualProjectedSavings; }

    public String getOptimizationStrategy() { return optimizationStrategy; }
    public void setOptimizationStrategy(String optimizationStrategy) { this.optimizationStrategy = optimizationStrategy; }

    public int getTotalMetricsAnalyzed() { return totalMetricsAnalyzed; }
    public void setTotalMetricsAnalyzed(int totalMetricsAnalyzed) { this.totalMetricsAnalyzed = totalMetricsAnalyzed; }

    public double getAvgCpuUtilization() { return avgCpuUtilization; }
    public void setAvgCpuUtilization(double avgCpuUtilization) { this.avgCpuUtilization = avgCpuUtilization; }

    public double getAvgMemoryUtilization() { return avgMemoryUtilization; }
    public void setAvgMemoryUtilization(double avgMemoryUtilization) { this.avgMemoryUtilization = avgMemoryUtilization; }

    public double getWastedResourcePercent() { return wastedResourcePercent; }
    public void setWastedResourcePercent(double wastedResourcePercent) { this.wastedResourcePercent = wastedResourcePercent; }

    public Instant getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(Instant analyzedAt) { this.analyzedAt = analyzedAt; }
}
