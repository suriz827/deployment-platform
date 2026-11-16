package com.zxr.task01;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DeploymentRepository extends JpaRepository<Deployment, String> {

    List<Deployment> findByStatus(Deployment.DeploymentStatus status);

    Optional<Deployment> findFirstByStatusAndProviderOrderByCreatedAtAsc(Deployment.DeploymentStatus status, Deployment.CloudProvider provider);

}
