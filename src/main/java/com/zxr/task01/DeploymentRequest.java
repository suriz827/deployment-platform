package com.zxr.task01;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class DeploymentRequest {

    @NotBlank(message = "Repository must not be blank.")
    private String repository;

    //@NotNull(message = "Cloud provider is required.")
    private Deployment.CloudProvider provider;

    public DeploymentRequest() {
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public Deployment.CloudProvider getProvider() {
        return provider;
    }

    public void setProvider(Deployment.CloudProvider provider) {
        this.provider = provider;
    }
}
