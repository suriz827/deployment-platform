package com.zxr.task01;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(name = "deployment.worker.enabled", havingValue = "true", matchIfMissing = true)
public class DeploymentWorker {

    private final DeploymentService deploymentService;

    private final Logger logger = LoggerFactory.getLogger(DeploymentWorker.class);

    public DeploymentWorker(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.MINUTES)
    public void deploymentWorker() {

        Optional<Deployment> oldestPendingLocalDeployment = deploymentService.getOldestPendingLocalDeployment();
        if(oldestPendingLocalDeployment.isPresent()){
            try{
               deploymentService.startLocalDeployment(oldestPendingLocalDeployment.get().getId());
           }catch (IOException exception){
               logger.error("Deployment {} failed", oldestPendingLocalDeployment.get().getId(), exception);
           }catch (InterruptedException exception){
               Thread.currentThread().interrupt();
               logger.warn("Deployment {} was interrupted", oldestPendingLocalDeployment.get().getId(), exception);
           }catch (DeploymentCancelledException exception){
                logger.info("Deployment {} was cancelled.", oldestPendingLocalDeployment.get().getId());
            }catch(InvalidDeploymentStateException exception){
                logger.warn("Invalid state during deployment {}: {}", oldestPendingLocalDeployment.get().getId(), exception.getMessage(), exception);
            }
       }
    }
}
