package org.egov.pgr.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "pgr_workflow")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private String id;

    @Column(name = "service_id", nullable = false)
    private String serviceId;

    @Column(name = "action", length = 64)
    private String action;

    @Column(name = "assignes", columnDefinition = "jsonb")
    private String assignes;

    @Column(name = "comments", length = 64)
    private String comments;

    @Column(name = "verification_documents", columnDefinition = "jsonb")
    private String verificationDocuments;

    // Audit fields
    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "last_modified_by")
    private String lastModifiedBy;

    @CreationTimestamp
    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @UpdateTimestamp
    @Column(name = "last_modified_time")
    private LocalDateTime lastModifiedTime;
}
