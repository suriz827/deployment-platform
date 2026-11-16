package com.zxr.task01;
import java.io.IOException;
import java.net.http.HttpClient;

public class ReadinessCheckManual {
    public static void main(String[] args) throws InterruptedException, IOException {
        DeploymentReadinessChecker checker =
                new DeploymentReadinessChecker(HttpClient.newHttpClient());
        DockerDeploymentExecutor executor = new DockerDeploymentExecutor();

        String containerID = executor.startContainer("task05-sample:local", "test-deployment");
        System.out.println(containerID);

        int hostPort = executor.getContainerHostPort(containerID);
        System.out.println(hostPort);

        boolean ready = checker.checkDeploymentReadiness(hostPort);
        System.out.println("Deployment ready: " + ready);
    }
}
