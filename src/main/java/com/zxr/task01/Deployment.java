package com.zxr.task01;

import jakarta.persistence.*;

import javax.management.monitor.GaugeMonitor;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "deployments")
public class Deployment {

    public enum CloudProvider{
        AWS,
        AZURE,
        LOCAL
    }

    public enum DeploymentStatus{
        PENDING,
        RUNNING,
        SUCCEEDED,
        FAILED,
        CANCELLED
    }

    @Id
    private String id;

    private String repository;

    @Enumerated(EnumType.STRING)
    private CloudProvider provider;

    @Enumerated(EnumType.STRING)
    private DeploymentStatus status;

    @Column(name = "container_id")
    private String containerID;

    @Column(name = "host_port")
    private Integer hostPort;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Deployment(String repository, CloudProvider provider) {
        this.id = UUID.randomUUID().toString();
        this.repository = validateRepository(repository);
        this.provider = Objects.requireNonNull(provider, "Cloud provider should not be null!");
        this.status = DeploymentStatus.PENDING;
        this.createdAt = Instant.now();
    }

    protected Deployment(){}

    public String getId() {
        return id;
    }

    public DeploymentStatus getStatus() {
        return status;
    }


    public String getRepository() {
        return repository;
    }


    public CloudProvider getProvider() {
        return provider;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public String getContainerID() {
        return containerID;
    }

    public Integer getHostPort() {
        return hostPort;
    }

    private static String validateRepository(String repository) {
        if(repository == null || repository.isBlank()){
            throw new IllegalArgumentException("Repository should not be empty!");
        }
        return repository;
    }

    public void cancel() {
        if(this.status == DeploymentStatus.PENDING || this.status == DeploymentStatus.RUNNING){
            this.status = DeploymentStatus.CANCELLED;
        }else{
            throw new InvalidDeploymentStateException("Cannot cancel deployment in status: " + this.status);
        }
    }

    public void markAsRunning(){
        if(this.status == DeploymentStatus.PENDING){
            this.status = DeploymentStatus.RUNNING;
        }else{
            throw new InvalidDeploymentStateException("The deployment is not in PENDING.");
        }
    }

    public void markAsSucceeded(){
        if(this.status == DeploymentStatus.RUNNING){
            this.status = DeploymentStatus.SUCCEEDED;
        }else{
            throw new InvalidDeploymentStateException("The deployment is not running.");
        }
    }

    public void markAsFailed(){
        if(this.status == DeploymentStatus.RUNNING){
            this.status = DeploymentStatus.FAILED;
        }else{
            throw new InvalidDeploymentStateException("The deployment is not running.");
        }
    }

    public void recordContainerID(String containerID){
        if(containerID == null){
            throw new IllegalArgumentException("Container id should not be null!");
        }
        if(this.status == DeploymentStatus.RUNNING){
            this.containerID = containerID;
        }else{
            throw new InvalidDeploymentStateException("The deployment is not running.");
        }
    }


    public void recordHostPort(Integer hostPort){
        if(hostPort == null || hostPort < 1 || hostPort > 65535){
            throw new IllegalArgumentException("Invalid port number!");
        }
        if(this.status == DeploymentStatus.RUNNING){
            this.hostPort = hostPort;
        }else{
            throw new InvalidDeploymentStateException("The deployment is not running.");
        }
    }
}
