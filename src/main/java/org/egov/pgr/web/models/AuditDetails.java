package org.egov.pgr.web.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Audit details model for tracking creation and modification
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditDetails {

    @JsonProperty("createdBy")
    private String createdBy;

    @JsonProperty("lastModifiedBy")
    private String lastModifiedBy;

    @JsonProperty("createdTime")
    private LocalDateTime createdTime;

    @JsonProperty("lastModifiedTime")
    private LocalDateTime lastModifiedTime;
}
