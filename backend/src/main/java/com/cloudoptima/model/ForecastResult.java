package com.cloudoptima.model;

import java.time.Instant;

public class ForecastResult {

    private String resourceId;
    private double predictedCpu;
    private double predictedMemory;
    private double emaComponent;
    private double linearRegressionComponent;
    private double lstmTrendComponent;
    private double confidenceScore;
    private String forecastHorizon;
    private Instant generatedAt;

    public ForecastResult() {
        this.generatedAt = Instant.now();
    }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public double getPredictedCpu() { return predictedCpu; }
    public void setPredictedCpu(double predictedCpu) { this.predictedCpu = predictedCpu; }

    public double getPredictedMemory() { return predictedMemory; }
    public void setPredictedMemory(double predictedMemory) { this.predictedMemory = predictedMemory; }

    public double getEmaComponent() { return emaComponent; }
    public void setEmaComponent(double emaComponent) { this.emaComponent = emaComponent; }

    public double getLinearRegressionComponent() { return linearRegressionComponent; }
    public void setLinearRegressionComponent(double linearRegressionComponent) { this.linearRegressionComponent = linearRegressionComponent; }

    public double getLstmTrendComponent() { return lstmTrendComponent; }
    public void setLstmTrendComponent(double lstmTrendComponent) { this.lstmTrendComponent = lstmTrendComponent; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getForecastHorizon() { return forecastHorizon; }
    public void setForecastHorizon(String forecastHorizon) { this.forecastHorizon = forecastHorizon; }

    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
}
