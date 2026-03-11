package com.cloudoptima.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class MetricIngestRequest {

    @NotBlank(message = "resourceId is required")
    private String resourceId;

    @NotBlank(message = "resourceType is required")
    private String resourceType;

    @NotNull @Min(0) @Max(100)
    private Double cpuUtilization;

    @NotNull @Min(0) @Max(100)
    private Double memoryUtilization;

    @Min(0)
    private double networkIn;

    @Min(0)
    private double networkOut;

    @Min(0)
    private double diskIoRead;

    @Min(0)
    private double diskIoWrite;

    @Min(0)
    private int activeConnections;

    private String region = "us-east-1";
    private String provider = "aws";

    public String getResourceId() { return resourceId; }
    public void setResourceId(String resourceId) { this.resourceId = resourceId; }

    public String getResourceType() { return resourceType; }
    public void setResourceType(String resourceType) { this.resourceType = resourceType; }

    public Double getCpuUtilization() { return cpuUtilization; }
    public void setCpuUtilization(Double cpuUtilization) { this.cpuUtilization = cpuUtilization; }

    public Double getMemoryUtilization() { return memoryUtilization; }
    public void setMemoryUtilization(Double memoryUtilization) { this.memoryUtilization = memoryUtilization; }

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

    public String getRegion() { return region; }
    public void setRegion(String region) { this.region = region; }

    public String getProvider() { return provider; }
    public void setProvider(String provider) { this.provider = provider; }
}
