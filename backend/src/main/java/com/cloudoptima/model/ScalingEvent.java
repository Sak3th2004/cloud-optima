package com.cloudoptima.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "scaling_events")
public class ScalingEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String resourceId;
    private String action;
    private int previousInstances;
    private int newInstances;
    private double confidenceScore;
    private String trigger;
    private Instant executedAt;

    public ScalingEvent() {
        this.executedAt = Instant.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public int getPreviousInstances() { return previousInstances; }
    public void setPreviousInstances(int previousInstances) { this.previousInstances = previousInstances; }

    public int getNewInstances() { return newInstances; }
    public void setNewInstances(int newInstances) { this.newInstances = newInstances; }

    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }

    public String getTrigger() { return trigger; }
    public void setTrigger(String trigger) { this.trigger = trigger; }

    public Instant getExecutedAt() { return executedAt; }
    public void setExecutedAt(Instant executedAt) { this.executedAt = executedAt; }
}
