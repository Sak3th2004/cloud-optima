package com.cloudoptima.model;

import java.time.Instant;
import java.util.List;

public class VectorSearchResult {

    private String matchedResourceId;
    private double similarityScore;
    private List<Double> queryVector;
    private double matchedAvgCpu;
    private double matchedAvgMemory;
    private String matchedPattern;
    private String recommendedAction;
    private Instant searchedAt;

    public VectorSearchResult() {
        this.searchedAt = Instant.now();
    }

    public String getMatchedResourceId() { return matchedResourceId; }
    public void setMatchedResourceId(String matchedResourceId) { this.matchedResourceId = matchedResourceId; }

    public double getSimilarityScore() { return similarityScore; }
    public void setSimilarityScore(double similarityScore) { this.similarityScore = similarityScore; }

    public List<Double> getQueryVector() { return queryVector; }
    public void setQueryVector(List<Double> queryVector) { this.queryVector = queryVector; }

    public double getMatchedAvgCpu() { return matchedAvgCpu; }
    public void setMatchedAvgCpu(double matchedAvgCpu) { this.matchedAvgCpu = matchedAvgCpu; }

    public double getMatchedAvgMemory() { return matchedAvgMemory; }
    public void setMatchedAvgMemory(double matchedAvgMemory) { this.matchedAvgMemory = matchedAvgMemory; }

    public String getMatchedPattern() { return matchedPattern; }
    public void setMatchedPattern(String matchedPattern) { this.matchedPattern = matchedPattern; }

    public String getRecommendedAction() { return recommendedAction; }
    public void setRecommendedAction(String recommendedAction) { this.recommendedAction = recommendedAction; }

    public Instant getSearchedAt() { return searchedAt; }
    public void setSearchedAt(Instant searchedAt) { this.searchedAt = searchedAt; }
}
