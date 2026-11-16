package com.zxr.task01;

import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
public class DeploymentController {

    private final DeploymentService deploymentService;

    public DeploymentController(DeploymentService deploymentService) {
        this.deploymentService = deploymentService;
    }

    @PostMapping("/deployments")
    public ResponseEntity<DeploymentResponse> deploy(@Valid @RequestBody DeploymentRequest request){
        Deployment deployed = deploymentService.createDeployment(request);
        DeploymentResponse response = new DeploymentResponse(deployed.getId(), deployed.getStatus(), deployed.getCreatedAt());
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/deployments/{id}")
    public ResponseEntity<DeploymentResponse> getDeployment(@PathVariable("id") String id){
        Deployment deployment = deploymentService.getDeployment(id);
        DeploymentResponse response = new DeploymentResponse(deployment.getId(), deployment.getStatus(), deployment.getCreatedAt());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @PostMapping("/deployments/{id}/cancel")
    public ResponseEntity<DeploymentResponse> cancelDeployment(@PathVariable("id") String id){
        Deployment cancelled = deploymentService.cancelDeployment(id);
        DeploymentResponse response = new DeploymentResponse(cancelled.getId(), cancelled.getStatus(), cancelled.getCreatedAt());
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/deployments/{id}/logs")
    public ResponseEntity<DeploymentLogResponse> getDeploymentLogs(@PathVariable("id") String id) throws IOException, InterruptedException {
        Deployment deployment = deploymentService.getDeployment(id);
        List<String> deploymentLogs = deploymentService.getDeploymentLogs(id);
        DeploymentLogResponse response = new DeploymentLogResponse(deployment.getId(), deployment.getStatus(), deployment.getCreatedAt());
        response.setDeploymentLogs(deploymentLogs);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}
