package com.zxr.task01;

import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class DockerDeploymentExecutor {

    public String listRunningContainers() throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "ps");
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String containers = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        int exitCode = process.waitFor();
        if(exitCode == 0){
            return containers;
        }
        throw new IOException("docker ps failed with exit code " + exitCode + ":" + containers);
    }

    public String startTask05() throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "run", "-d", "--name", "task05-managed-1", "-p", "127.0.0.1:8081:8081", "task05-sample:local");
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String containerID = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        int exitCode = process.waitFor();
        if(exitCode == 0){
            return containerID;
        }
        throw new IOException("docker deployment failed with exit code " + exitCode + ":" + containerID);
    }

    public String startContainer(String imageName, String containerName) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "run", "-d", "--name", containerName, "-p", "127.0.0.1::8081", imageName);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String containerID = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        int exitCode = process.waitFor();
        if(exitCode == 0){
            return containerID;
        }
        throw new IOException("docker deployment failed with exit code " + exitCode + ":" + containerID);
    }

    public int getContainerHostPort(String containerID) throws IOException, InterruptedException{
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "port", containerID, "8081/tcp");
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String hostAddress = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        int exitCode = process.waitFor();
        if(exitCode == 0){
            if(!hostAddress.isBlank()){
                int separator = hostAddress.lastIndexOf(':');
                if(separator == -1){
                    throw new IOException("Couldn't get port correctly.");
                }
                String hostPort = hostAddress.substring(separator+1);
                try{
                    int hostPortValue = Integer.parseInt(hostPort);
                    if(hostPortValue < 1 || hostPortValue > 65535){
                        throw new IOException("Invalid TCP port number!");
                    }
                    return hostPortValue;
                }catch (NumberFormatException exception){
                    throw new IOException("Invalid host port returned by Docker", exception);
                }
            }else{
                throw new IOException("Returned nothing when checking host port.");
            }
        }else{
            throw new IOException("Exit code " + exitCode + " of container " + containerID +" : "+ hostAddress);
        }
    }

    public void stopContainer(String containerID) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "stop", containerID);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String returnValue = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        int exitCode = process.waitFor();
        if(exitCode == 0){
        }else{
            throw new IOException("Exit code " + exitCode + " of stopping container " + containerID +" : "+ returnValue);
        }
    }

    public void removeContainer(String containerID) throws IOException, InterruptedException {
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "rm", containerID);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        String returnValue = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
        int exitCode = process.waitFor();
        if(exitCode == 0){
        }else{
            throw new IOException("Exit code " + exitCode + " of removing container " + containerID +" : "+ returnValue);
        }
    }

    public List<String> getContainerLogs(String containerID) throws InterruptedException, IOException {
        List<String> deploymentLogs = new ArrayList<>();
        ProcessBuilder processBuilder = new ProcessBuilder("docker", "logs", "--tail", "100", containerID);
        processBuilder.redirectErrorStream(true);
        Process process = processBuilder.start();
        try(BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))){
            String line;
            while((line = reader.readLine()) != null){
                deploymentLogs.add(line);
            }
        }
        int exitCode = process.waitFor();
        if(exitCode != 0){
            throw new IOException("Failed to retrieve Docker logs. Exit code: " + exitCode + ". Details: " + deploymentLogs);
        }
        return deploymentLogs;
    }
}
