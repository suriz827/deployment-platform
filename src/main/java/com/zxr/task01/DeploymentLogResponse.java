package com.zxr.task01;

import java.time.Instant;
import java.util.List;

public class DeploymentLogResponse {

    private String deploymentId;

    private Deployment.DeploymentStatus status;

    private Instant createdAt;

    public String getDeploymentId() {
        return deploymentId;
    }

    public Deployment.DeploymentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public List<String> getDeploymentLogs() {
        return deploymentLogs;
    }

    private List<String> deploymentLogs;

    public DeploymentLogResponse(String deploymentId, Deployment.DeploymentStatus status, Instant createdAt) {
        this.deploymentId = deploymentId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public void setDeploymentLogs(List<String> deploymentLogs) {
        this.deploymentLogs = deploymentLogs;
    }
}
