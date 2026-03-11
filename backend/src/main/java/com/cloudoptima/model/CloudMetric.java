package com.cloudoptima.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import java.time.Instant;

@Document(collection = "cloud_metrics")
public class CloudMetric {

    @Id
    private String id;

    @Indexed
    private String resourceId;

    @Indexed
    private String resourceType;

    private double cpuUtilization;
    private double memoryUtilization;
    private double networkIn;
    private double networkOut;
    private double diskIoRead;
    private double diskIoWrite;
    private int activeConnections;

    @Indexed
    private Instant timestamp;

    private String region;
    private String provider;

    public CloudMetric() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public double getCpuUtilization() { return cpuUtilization; }
    public void setCpuUtilization(double cpuUtilization) { this.cpuUtilization = cpuUtilization; }

    public double getMemoryUtilization() { return memoryUtilization; }
    public void setMemoryUtilization(double memoryUtilization) { this.memoryUtilization = memoryUtilization; }

    public double getNetworkIn() { return networkIn; }
    public void setNetworkIn(double networkIn) { this.networkIn = networkIn; }

    public double getNetworkOut() { return networkOut; }
    public void setNetworkOut(double networkOut) { this.networkOut = networkOut; }

    public double getDiskIoRead() { return diskIoRead; }
    public void setDiskIoRead(double diskIoRead) { this.diskIoRead = diskIoRead; }

    public double getDiskIoWrite() { return diskIoWrite; }
    public void setDiskIoWrite(double diskIoWrite) { this.diskIoWrite = diskIoWrite; }

    public int getActiveConnections() { return activeConnections; }
    public void setActiveConnections(int activeConnections) { this.activeConnections = activeConnections; }

    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
}
