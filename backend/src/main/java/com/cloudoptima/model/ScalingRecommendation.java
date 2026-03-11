package com.cloudoptima.model;

import java.time.Instant;

public class ScalingRecommendation {

    private String resourceId;
    private String resourceType;
    private String action;
    private int currentInstances;
    private int recommendedInstances;
    private double confidenceScore;
    private String reason;
    private double predictedCpuPeak;
    private double predictedMemoryPeak;
    private double currentCostPerHour;
    private double optimizedCostPerHour;
    private double savingsPercent;
    private String urgency;
    private Instant generatedAt;

    public ScalingRecommendation() {
        this.generatedAt = Instant.now();
    }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public int getCurrentInstances() { return currentInstances; }
    public void setCurrentInstances(int currentInstances) { this.currentInstances = currentInstances; }

    public int getRecommendedInstances() { return recommendedInstances; }
    public void setRecommendedInstances(int recommendedInstances) { this.recommendedInstances = recommendedInstances; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public double getPredictedCpuPeak() { return predictedCpuPeak; }
    public void setPredictedCpuPeak(double predictedCpuPeak) { this.predictedCpuPeak = predictedCpuPeak; }

    public double getPredictedMemoryPeak() { return predictedMemoryPeak; }
    public void setPredictedMemoryPeak(double predictedMemoryPeak) { this.predictedMemoryPeak = predictedMemoryPeak; }

    public double getCurrentCostPerHour() { return currentCostPerHour; }
    public void setCurrentCostPerHour(double currentCostPerHour) { this.currentCostPerHour = currentCostPerHour; }

    public double getOptimizedCostPerHour() { return optimizedCostPerHour; }
    public void setOptimizedCostPerHour(double optimizedCostPerHour) { this.optimizedCostPerHour = optimizedCostPerHour; }

    public double getSavingsPercent() { return savingsPercent; }
    public void setSavingsPercent(double savingsPercent) { this.savingsPercent = savingsPercent; }

    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }

    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
}
