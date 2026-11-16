package com.zxr.task01;

import org.junit.jupiter.api.Test;

import java.io.IOException;

public class DockerDeploymentExecutorTest {

    DockerDeploymentExecutor dockerDeploymentExecutor;

    @Test
    public void listRunningContainersTest() throws IOException, InterruptedException {
        dockerDeploymentExecutor = new DockerDeploymentExecutor();
        String containers = dockerDeploymentExecutor.listRunningContainers();
        System.out.println(containers);
    }

    @Test
    public void startTask05Test() throws IOException, InterruptedException {
        dockerDeploymentExecutor = new DockerDeploymentExecutor();
        String containerID = dockerDeploymentExecutor.startTask05();
        System.out.println(containerID);
    }

    @Test
    public void startContainerTest() throws IOException, InterruptedException {
        dockerDeploymentExecutor = new DockerDeploymentExecutor();
        String containerID = dockerDeploymentExecutor.startContainer("task05-sample:local", "deployment-a");
        System.out.println(containerID);
    }
}
