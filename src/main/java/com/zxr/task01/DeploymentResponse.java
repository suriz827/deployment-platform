package com.zxr.task01;

import java.time.Instant;

public class DeploymentResponse {

    private String deploymentId;

    private Deployment.DeploymentStatus status;

    private Instant createdAt;

    public DeploymentResponse(String deploymentId, Deployment.DeploymentStatus status, Instant createdAt) {
        this.deploymentId = deploymentId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getDeploymentId() {
        return deploymentId;
    }

    public Deployment.DeploymentStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
