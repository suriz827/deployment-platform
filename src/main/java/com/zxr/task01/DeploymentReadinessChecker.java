package com.zxr.task01;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class DeploymentReadinessChecker {

    private final HttpClient httpClient;

    public DeploymentReadinessChecker(HttpClient httpClient) {
        this.httpClient = httpClient;
    }

    public boolean checkDeploymentReadiness(int port) throws InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:"+ port + "/actuator/health/readiness"))
                .timeout(Duration.ofSeconds(2))
                .GET()
                .build();
        Duration duration = Duration.ofMinutes(3);
        long startTime = System.nanoTime();
        ObjectMapper mapper = new ObjectMapper();
        while(System.nanoTime() - startTime < duration.toNanos()){
            HttpResponse<String> response = null;
            try {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
                if(response.statusCode() == 200){
                    JsonNode jsonNode = mapper.readTree(response.body());
                    if(jsonNode != null && "UP".equals(jsonNode.path("status").asString())){
                        return true;
                    }
                }
            } catch (IOException | JacksonException _) {

            }

            Thread.sleep(5000);
        }
        return false;
    }
}
