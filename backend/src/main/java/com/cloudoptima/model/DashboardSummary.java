package com.cloudoptima.model;

import java.time.Instant;

public class DashboardSummary {

    private long totalMetrics;
    private long totalResources;
    private double avgCpu;
    private double avgMemory;
    private double peakCpu;
    private double peakMemory;
    private double currentMonthlyCost;
    private double optimizedMonthlyCost;
    private double savingsPercent;
    private double annualSavings;
    private int activeRecommendations;
    private int scalingEventsToday;
    private Instant lastUpdated;

    public DashboardSummary() {
        this.lastUpdated = Instant.now();
    }

    public long getTotalMetrics() { return totalMetrics; }
    public void setTotalMetrics(long totalMetrics) { this.totalMetrics = totalMetrics; }

    public long getTotalResources() { return totalResources; }
    public void setTotalResources(long totalResources) { this.totalResources = totalResources; }

    public double getAvgCpu() { return avgCpu; }
    public void setAvgCpu(double avgCpu) { this.avgCpu = avgCpu; }

    public double getAvgMemory() { return avgMemory; }
    public void setAvgMemory(double avgMemory) { this.avgMemory = avgMemory; }

    public double getPeakCpu() { return peakCpu; }
    public void setPeakCpu(double peakCpu) { this.peakCpu = peakCpu; }

    public double getPeakMemory() { return peakMemory; }
    public void setPeakMemory(double peakMemory) { this.peakMemory = peakMemory; }

    public double getCurrentMonthlyCost() { return currentMonthlyCost; }
    public void setCurrentMonthlyCost(double currentMonthlyCost) { this.currentMonthlyCost = currentMonthlyCost; }

    public double getOptimizedMonthlyCost() { return optimizedMonthlyCost; }
    public void setOptimizedMonthlyCost(double optimizedMonthlyCost) { this.optimizedMonthlyCost = optimizedMonthlyCost; }

    public double getSavingsPercent() { return savingsPercent; }
    public void setSavingsPercent(double savingsPercent) { this.savingsPercent = savingsPercent; }

    public double getAnnualSavings() { return annualSavings; }
    public void setAnnualSavings(double annualSavings) { this.annualSavings = annualSavings; }

    public int getActiveRecommendations() { return activeRecommendations; }
    public void setActiveRecommendations(int activeRecommendations) { this.activeRecommendations = activeRecommendations; }

    public int getScalingEventsToday() { return scalingEventsToday; }
    public void setScalingEventsToday(int scalingEventsToday) { this.scalingEventsToday = scalingEventsToday; }

    public Instant getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(Instant lastUpdated) { this.lastUpdated = lastUpdated; }
}
