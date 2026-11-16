package com.zxr.task01;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DeploymentServiceTest {

    @Mock
    DeploymentRepository deploymentRepository;

    @Mock
    DockerDeploymentExecutor dockerDeploymentExecutor;

    @Mock
    DeploymentReadinessChecker deploymentReadinessChecker;

    @InjectMocks
    DeploymentService deploymentService;


    @Test
    public void shouldCancelAndSavePendingDeployment(){
        Deployment test = new Deployment("test-repository", Deployment.CloudProvider.AWS);
        String id = test.getId();
        when(deploymentRepository.findById(id)).thenReturn(Optional.of(test));
        when(deploymentRepository.save(test)).thenReturn(test);
        Deployment result = deploymentService.cancelDeployment(id);
        assertEquals(Deployment.DeploymentStatus.CANCELLED, result.getStatus());
        assertSame(test, result);
        verify(deploymentRepository).save(test);
        verify(deploymentRepository).findById(id);
    }

    @Test
    public void shouldReturnNotFoundDeployment(){
        Deployment deployment = new Deployment("test-repository", Deployment.CloudProvider.AWS);
        String id = deployment.getId();
        when(deploymentRepository.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> {
           deploymentService.cancelDeployment(id);
        });
        verify(deploymentRepository, never()).save(any());
    }

    @Test
    public void shouldReturnInvalidStatusToCancel(){
        Deployment deployment = new Deployment("test-repository", Deployment.CloudProvider.AZURE);
        String id = deployment.getId();
        deployment.cancel();
        when(deploymentRepository.findById(id)).thenReturn(Optional.of(deployment));
        assertThrows(InvalidDeploymentStateException.class, () -> {
            deploymentService.cancelDeployment(id);
        });
        assertEquals(Deployment.DeploymentStatus.CANCELLED, deployment.getStatus());
        verify(deploymentRepository).findById(id);
        verify(deploymentRepository, never()).save(any());
    }

    @Test
    public void shouldStartLocalDeployment() throws IOException, InterruptedException {
        Deployment deployment = new Deployment("test-repository", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();

        when(deploymentRepository.findById(id)).thenReturn(Optional.of(deployment));
        when(dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment"+id))
                .thenReturn("docker-container-123");
        //String containerID = deploymentService.startLocalDeployment(id);
        //assertEquals("docker-container-123", containerID);
        verify(dockerDeploymentExecutor).startContainer("task05-sample:local", "deployment"+id);
    }

    @Test
    public void shouldRejectDeployment() throws IOException, InterruptedException {
        Deployment deployment = new Deployment("test-repository", Deployment.CloudProvider.AWS);
        String id = deployment.getId();

        when(deploymentRepository.findById(id)).thenReturn(Optional.of(deployment));
        assertThrows(IllegalArgumentException.class, () -> {
           deploymentService.startLocalDeployment(id);
        });
        verifyNoInteractions(dockerDeploymentExecutor);
    }

    @Test
    public void shouldRejectRunningDeployment() throws IOException, InterruptedException {
        String id = "test-id";
        Deployment deployment = mock(Deployment.class);
        when(deployment.getProvider()).thenReturn(Deployment.CloudProvider.LOCAL);
        when(deployment.getStatus()).thenReturn(Deployment.DeploymentStatus.RUNNING);
        when(deploymentRepository.findById(id)).thenReturn(Optional.of(deployment));
        assertThrows(InvalidDeploymentStateException.class, () -> {
            deploymentService.startLocalDeployment(id);
        });
        verifyNoInteractions(dockerDeploymentExecutor);
    }

    @Test
    public void shouldTransitionToRunningFromPending(){
        Deployment deployment = new Deployment("test-333", Deployment.CloudProvider.LOCAL);
        when(deploymentRepository.findById(deployment.getId())).thenReturn(Optional.of(deployment));
        when(deploymentRepository.save(deployment)).thenReturn(deployment);
        deployment = deploymentService.markAsRunning(deployment.getId());
        assertEquals("test-333", deployment.getRepository());
        assertEquals(Deployment.CloudProvider.LOCAL, deployment.getProvider());
        assertEquals(Deployment.DeploymentStatus.RUNNING, deployment.getStatus());
        verify(deploymentRepository).save(deployment);
    }

    @Test
    public void shouldPersistRunningBeforeCallingDockerDeploymentExecutor() throws IOException, InterruptedException {
        Deployment deployment = new Deployment("test-111", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();
        when(deploymentRepository.findById(id)).thenReturn(Optional.of(deployment));
        when(deploymentRepository.save(deployment)).thenReturn(deployment);
        when(dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment"+id)).thenReturn("test-container-id");
//        DeploymentRepository deploymentRepository = mock(DeploymentRepository.class); we don't need these two lines here because we already injects mock above.
//        DockerDeploymentExecutor dockerDeploymentExecutor = mock(DockerDeploymentExecutor.class);

        deploymentService.startLocalDeployment(id);
        InOrder inOrder = inOrder(deploymentRepository, dockerDeploymentExecutor);
        inOrder.verify(deploymentRepository).save(deployment);
        inOrder.verify(dockerDeploymentExecutor).startContainer("task05-sample:local", "deployment"+id);
    }

    @Test
    public void shouldThrowIOException() throws InterruptedException, IOException {
        Deployment deployment = new Deployment("test-111", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();
        when(deploymentRepository.findById(id)).thenReturn(Optional.of(deployment));
        when(deploymentRepository.save(deployment)).thenReturn(deployment);
        when(dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment"+id))
                .thenThrow(IOException.class);

        assertThrows(IOException.class, () -> {
            deploymentService.startLocalDeployment(id);
        });
        assertEquals(Deployment.DeploymentStatus.FAILED, deployment.getStatus());
        verify(deploymentRepository, times(2)).save(deployment);
    }

    @Test
    public void shouldReturnSucceeded() throws IOException, InterruptedException {
        Deployment deployment = new Deployment("test-444", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();
        when(deploymentRepository.findById(deployment.getId())).thenReturn(Optional.of(deployment));
        when(deploymentRepository.save(deployment)).thenReturn(deployment);
        when(dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment"+id)).thenReturn("container-333");
        when(dockerDeploymentExecutor.getContainerHostPort("container-333")).thenReturn(55555);
        when(deploymentReadinessChecker.checkDeploymentReadiness(55555)).thenReturn(true);
        //String containerID = deploymentService.startLocalDeployment(id);
        //assertEquals("container-333", containerID);
        assertEquals(Deployment.DeploymentStatus.SUCCEEDED, deployment.getStatus());
        verify(deploymentRepository, times(2)).save(deployment);
        verify(deploymentReadinessChecker).checkDeploymentReadiness(55555);
    }

    @Test
    public void shouldMarkDeploymentFailedWhenReadinessTimesOut() throws IOException, InterruptedException {
        Deployment deployment = new Deployment("test-555", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();
        when(deploymentRepository.findById(deployment.getId())).thenReturn(Optional.of(deployment));
        when(deploymentRepository.save(deployment)).thenReturn(deployment);
        when(dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment"+id)).thenReturn("container-555");
        when(dockerDeploymentExecutor.getContainerHostPort("container-555")).thenReturn(55555);
        when(deploymentReadinessChecker.checkDeploymentReadiness(55555)).thenReturn(false);
        assertThrows(IOException.class, () -> {
            deploymentService.startLocalDeployment(id);
        });
        assertEquals(Deployment.DeploymentStatus.FAILED, deployment.getStatus());
        verify(deploymentReadinessChecker).checkDeploymentReadiness(55555);
        verify(deploymentRepository, times(2)).save(deployment);
    }

}
