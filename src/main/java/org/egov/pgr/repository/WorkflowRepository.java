package org.egov.pgr.repository;

import org.egov.pgr.repository.entity.WorkflowEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkflowRepository extends JpaRepository<WorkflowEntity, String> {

    List<WorkflowEntity> findByServiceId(String serviceId);

    List<WorkflowEntity> findByServiceIdOrderByCreatedTimeDesc(String serviceId);
}