package com.zxr.task01;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.OptimisticLockingFailureException;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@DataJpaTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class DeploymentRepositoryIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private DeploymentRepository deploymentRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldSaveAndRetrieveDeployment(){
        Deployment deployment = new Deployment("test-repository-01", Deployment.CloudProvider.AWS);
        String id = deployment.getId();
        deploymentRepository.save(deployment);
        entityManager.flush();
        entityManager.clear();
        Deployment result = deploymentRepository.findById(id).orElseThrow();
        assertEquals(deployment.getId(), result.getId());
        assertEquals(Deployment.DeploymentStatus.PENDING, result.getStatus());
        assertEquals(Deployment.CloudProvider.AWS, result.getProvider());
        assertEquals("test-repository-01", result.getRepository());
    }

    @Test
    void shouldReturnOldestPendingLocalDeployment(){
        Deployment deployment = new Deployment("test-repository-local-succeeded", Deployment.CloudProvider.LOCAL);
        deployment.markAsRunning();
        deployment.markAsSucceeded();
        deploymentRepository.save(deployment);
        Deployment aws_deployment = new Deployment("test-repository-AWS", Deployment.CloudProvider.AWS);
        String aws_id = aws_deployment.getId();
        deploymentRepository.save(aws_deployment);
        Deployment local_deployment = new Deployment("test-repository-local", Deployment.CloudProvider.LOCAL);
        String local_id = local_deployment.getId();
        deploymentRepository.save(local_deployment);
        Deployment new_local_deployment = new Deployment("test-repository-local-2", Deployment.CloudProvider.LOCAL);
        String new_local_id = new_local_deployment.getId();
        deploymentRepository.save(new_local_deployment);
        entityManager.flush();
        entityManager.clear();
        Deployment result = deploymentRepository.findFirstByStatusAndProviderOrderByCreatedAtAsc(Deployment.DeploymentStatus.PENDING, Deployment.CloudProvider.LOCAL).orElseThrow();
        assertEquals(local_id, result.getId());
        assertEquals(Deployment.DeploymentStatus.PENDING, result.getStatus());
        assertEquals(Deployment.CloudProvider.LOCAL, result.getProvider());
    }

    @Test
    void shouldNotReturnEmptyWhenNoPendingLocalDeploymentExists(){
        Deployment deployment1 = new Deployment("test-repository-1", Deployment.CloudProvider.AWS);
        deploymentRepository.save(deployment1);
        Deployment deployment2 = new Deployment("test-repository-2", Deployment.CloudProvider.AZURE);
        deploymentRepository.save(deployment2);
        Deployment deployment3 = new Deployment("test-repository-3", Deployment.CloudProvider.AWS);
        deploymentRepository.save(deployment3);
        entityManager.flush();
        entityManager.clear();
        Optional<Deployment> result = deploymentRepository.findFirstByStatusAndProviderOrderByCreatedAtAsc(Deployment.DeploymentStatus.PENDING, Deployment.CloudProvider.LOCAL);
        assertTrue(result.isEmpty());
    }


    @Test
    void shouldPerformDBOptimisticLocking(){
        Deployment deployment = new Deployment("test-repository-nov8-1", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();
        deploymentRepository.saveAndFlush(deployment);
        entityManager.clear();

        Deployment deployment1 = deploymentRepository.findById(id).orElseThrow();
        entityManager.clear();
        Deployment deployment2 = deploymentRepository.findById(id).orElseThrow();
        entityManager.clear();

        deployment1.markAsRunning();
        deployment1.markAsSucceeded();
        deploymentRepository.saveAndFlush(deployment1);
        entityManager.clear();

        deployment2.cancel();
        assertThrows(OptimisticLockingFailureException.class, () -> {
           deploymentRepository.save(deployment2);
        });
    }

}
