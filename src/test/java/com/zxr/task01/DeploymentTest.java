package com.zxr.task01;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

public class DeploymentTest {

    @Test
    void shouldCancelPendingDeployment(){
        Deployment deployment = new Deployment("test-repository", Deployment.CloudProvider.AWS);
        deployment.cancel();
        assertEquals(Deployment.DeploymentStatus.CANCELLED, deployment.getStatus());
    }

    @Test
    void shouldRejectCancellationWhenAlreadyCancelled(){
        Deployment deployment = new Deployment("test-repository", Deployment.CloudProvider.AZURE);
        deployment.cancel();
        assertThrows(InvalidDeploymentStateException.class, () -> {
            deployment.cancel();
        });
    }

    @Test
    void shouldMarkDeploymentAsRunning(){
        Deployment deployment = new Deployment("test-456", Deployment.CloudProvider.AWS);
        deployment.markAsRunning();
        assertEquals(Deployment.DeploymentStatus.RUNNING, deployment.getStatus());
    }

    @Test
    void shouldRejectDeploymentAsRunning(){
        Deployment deployment = new Deployment("test-456", Deployment.CloudProvider.AWS);
        deployment.cancel();
        assertThrows(InvalidDeploymentStateException.class, deployment::markAsRunning);
    }

    @Test
    void shouldRejectDeploymentAsRunningWhenSucceeded(){
        Deployment deployment = new Deployment("test-2", Deployment.CloudProvider.AZURE);
        deployment.markAsRunning();
        deployment.markAsSucceeded();
        assertThrows(InvalidDeploymentStateException.class, deployment::markAsRunning);
    }

    @Test
    void shouldMarkDeploymentAsSucceeded(){
        Deployment deployment = new Deployment("test-456", Deployment.CloudProvider.AWS);
        deployment.markAsRunning();
        deployment.markAsSucceeded();
        assertEquals(Deployment.DeploymentStatus.SUCCEEDED, deployment.getStatus());
    }

    @Test
    void shouldRejectDeploymentAsSucceeded(){
        Deployment deployment = new Deployment("test-456", Deployment.CloudProvider.AWS);
        deployment.markAsRunning();
        deployment.markAsFailed();
        assertThrows(InvalidDeploymentStateException.class, deployment::markAsSucceeded);
    }

    @Test
    void shouldRejectDeploymentAsSucceededNorFailed(){
        Deployment deployment = new Deployment("test-111", Deployment.CloudProvider.AZURE);
        assertThrows(InvalidDeploymentStateException.class, deployment::markAsSucceeded);
        assertThrows(InvalidDeploymentStateException.class, deployment::markAsFailed);
    }

    @Test
    void shouldMarkDeploymentAsFailed(){
        Deployment deployment = new Deployment("test-456", Deployment.CloudProvider.AWS);
        deployment.markAsRunning();
        deployment.markAsFailed();
        assertEquals(Deployment.DeploymentStatus.FAILED, deployment.getStatus());
    }


}
