package org.egov.pgr.repository.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pgr_service")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceEntity {

    @Id
    @Column(name = "id")
    private String id;

    @Column(name = "tenant_id", nullable = false, length = 64)
    private String tenantId;

    @Column(name = "service_code", nullable = false, length = 64)
    private String serviceCode;

    @Column(name = "service_request_id", length = 128)
    private String serviceRequestId;

    @Column(name = "description", length = 256)
    private String description;

    @Column(name = "account_id", length = 64)
    private String accountId;

    @Column(name = "application_status")
    private String applicationStatus;

    @Column(name = "source", length = 64)
    private String source;

    @Column(name = "additional_detail", columnDefinition = "jsonb")
    private String additionalDetail;

    // Citizen information
    @Column(name = "citizen_id")
    private String citizenId;

    @Column(name = "citizen_name")
    private String citizenName;

    @Column(name = "citizen_mobile")
    private String citizenMobile;

    @Column(name = "citizen_email")
    private String citizenEmail;

    // Address information
    @Column(name = "address_id")
    private String addressId;

    @Column(name = "address_detail", columnDefinition = "jsonb")
    private String addressDetail;

    @Column(name = "latitude")
    private Double latitude;

    @Column(name = "longitude")
    private Double longitude;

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

