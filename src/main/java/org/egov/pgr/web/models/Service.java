package org.egov.pgr.web.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Service request instance raised for a particular service
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Service {

    @JsonProperty("id")
    private String id;

    @JsonProperty("tenantId")
    @NotBlank(message = "tenantId is required")
    @Size(min = 2, max = 64, message = "tenantId must be between 2 and 64 characters")
    private String tenantId;

    @JsonProperty("serviceCode")
    @NotBlank(message = "serviceCode is required")
    @Size(min = 2, max = 64, message = "serviceCode must be between 2 and 64 characters")
    private String serviceCode;

    @JsonProperty("serviceRequestId")
    private String serviceRequestId;

    @JsonProperty("description")
    @Size(min = 2, max = 256, message = "description must be between 2 and 256 characters")
    private String description;

    @JsonProperty("accountId")
    @Size(min = 2, max = 64, message = "accountId must be between 2 and 64 characters")
    private String accountId;

    @JsonProperty("additionalDetail")
    private Object additionalDetail;

    @JsonProperty("applicationStatus")
    private String applicationStatus;

    @JsonProperty("source")
    @Size(min = 2, max = 64, message = "source must be between 2 and 64 characters")
    private String source;

    @JsonProperty("citizen")
    @Valid
    private UserInfo citizen;

    @JsonProperty("address")
    @Valid
    private Address address;

    @JsonProperty("auditDetails")
    @Valid
    private AuditDetails auditDetails;
}
