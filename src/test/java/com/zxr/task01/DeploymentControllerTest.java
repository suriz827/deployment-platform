package com.zxr.task01;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.io.IOException;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "deployment.worker.enabled=false")
@AutoConfigureMockMvc
public class DeploymentControllerTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    DeploymentService deploymentService;

    @Autowired
    DeploymentRepository deploymentRepository;

    @MockitoBean
    DockerDeploymentExecutor dockerDeploymentExecutor;

    @Test
    void shouldReturn500WhenDockerLogsFail() throws Exception {
        Deployment deployment = new Deployment("Test-1015", Deployment.CloudProvider.LOCAL);
        String id = deployment.getId();
        deploymentRepository.saveAndFlush(deployment);
        deployment.markAsRunning();
        deploymentService.markAsRunning(id);
        deploymentService.recordContainerID(id, "test-1015-container");
        when(dockerDeploymentExecutor.getContainerLogs("test-1015-container")).thenThrow(new IOException("Simulated docker failure."));

        mockMvc.perform(get("/deployments/{id}/logs", id))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500));
    }
}
