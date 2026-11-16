package com.zxr.task01;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.InvalidPropertiesFormatException;
import java.util.List;
import java.util.Optional;

@Service
public class DeploymentService {

    private final DeploymentRepository deploymentRepository;
    private final DockerDeploymentExecutor dockerDeploymentExecutor;
    private final DeploymentReadinessChecker deploymentReadinessChecker;

    public DeploymentService(DeploymentRepository deploymentRepository, DockerDeploymentExecutor dockerDeploymentExecutor, DeploymentReadinessChecker deploymentReadinessChecker) {
        this.deploymentRepository = deploymentRepository;
        this.dockerDeploymentExecutor = dockerDeploymentExecutor;
        this.deploymentReadinessChecker = deploymentReadinessChecker;
    }

    public Deployment createDeployment(DeploymentRequest request){

        Deployment deployment = new Deployment(request.getRepository(), request.getProvider());
        deployment = deploymentRepository.save(deployment);
        return deployment;
    }

    public Deployment getDeployment(String id){
        return deploymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No deployment is associated with this id: " + id));
    }

    public Deployment cancelDeployment(String id) {
        Deployment deployment = getDeployment(id);
        if(deployment.getStatus() == Deployment.DeploymentStatus.PENDING){
            deployment.cancel();
            return deploymentRepository.save(deployment);
        }else if(deployment.getStatus() == Deployment.DeploymentStatus.RUNNING){
            deployment.cancel();
            deployment = deploymentRepository.save(deployment);
        }else{
            throw new InvalidDeploymentStateException("The deployment cannot be cancalled because it has already " + deployment.getStatus());
        }
        return deployment;
    }

    public boolean checkIfCancelled(String id){
        Deployment deployment = getDeployment(id);
        return deployment.getStatus() == Deployment.DeploymentStatus.CANCELLED;
    }

    public void abortIfCancelled(String id){
        Deployment deployment = getDeployment(id);
        if(deployment.getStatus() != Deployment.DeploymentStatus.CANCELLED){
            return;
        }else{
            throw new DeploymentCancelledException("The deployment has already been cancelled!");
        }
    }

    public Deployment markAsRunning(String id){
        Deployment deployment = getDeployment(id);
        deployment.markAsRunning();
        return deploymentRepository.save(deployment);
    }

    public Deployment markAsFailed(String id){
        Deployment deployment = getDeployment(id);
        deployment.markAsFailed();;
        return deploymentRepository.save(deployment);
    }

    public Deployment markAsSucceeded(String id){
        Deployment deployment = getDeployment(id);
        deployment.markAsSucceeded();
        return deploymentRepository.save(deployment);
    }

    public Deployment recordContainerID(String id, String containerID){
        Deployment deployment = getDeployment(id);
        deployment.recordContainerID(containerID);
        return deploymentRepository.save(deployment);
    }

    public Deployment recordHostPort(String id, Integer hostPort){
        Deployment deployment = getDeployment(id);
        deployment.recordHostPort(hostPort);
        return deploymentRepository.save(deployment);
    }

    public List<Deployment> getAllPendingDeployments(){
        return deploymentRepository.findByStatus(Deployment.DeploymentStatus.PENDING);
    }

    public Optional<Deployment> getOldestPendingLocalDeployment(){
        return deploymentRepository.findFirstByStatusAndProviderOrderByCreatedAtAsc(Deployment.DeploymentStatus.PENDING, Deployment.CloudProvider.LOCAL);
    }

    public void startLocalDeployment(String id) throws InterruptedException, IOException {
        Deployment deployment = getDeployment(id);
        if(deployment.getProvider() != Deployment.CloudProvider.LOCAL){
            throw new IllegalArgumentException("This is not a local deployment!");
        }
        if(deployment.getStatus() != Deployment.DeploymentStatus.PENDING){
            throw new InvalidDeploymentStateException("The deployment status should be pending to be deployed.");
        }
        deployment = markAsRunning(id);
        String containerID = null;
        int hostPort;
        boolean ifSucceeded;
        try{
            containerID = dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment-"+id);
            abortIfCancelled(id);
            recordContainerID(id, containerID);
            hostPort = dockerDeploymentExecutor.getContainerHostPort(containerID);
            abortIfCancelled(id);
            recordHostPort(id, hostPort);
            ifSucceeded = deploymentReadinessChecker.checkDeploymentReadiness(hostPort);
            abortIfCancelled(id);
            if(ifSucceeded){
                markAsSucceeded(id);
            }else {
                markAsFailed(id);
            }
        }catch(IOException exception){
            if(!checkIfCancelled(id)){
                markAsFailed(id);
                throw new IOException(exception);
            }
        }finally {
            if(getDeployment(id).getStatus() == Deployment.DeploymentStatus.CANCELLED && containerID != null){
                dockerDeploymentExecutor.stopContainer(containerID);
                dockerDeploymentExecutor.removeContainer(containerID);
            }
        }
    }

    public List<String> getDeploymentLogs(String id) throws IOException, InterruptedException {
        Deployment deployment = getDeployment(id);
        String containerID = deployment.getContainerID();
        if(containerID == null || containerID.isBlank()){
            throw new DeploymentLogsUnavailableException("There is no container associated with this deployment " + deployment.getId());
        }
        return dockerDeploymentExecutor.getContainerLogs(containerID);
    }
}
