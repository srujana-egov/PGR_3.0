package org.egov.pgr.web.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Search request model for service requests
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceSearchRequest {

    @JsonProperty("RequestInfo")
    @NotNull(message = "RequestInfo is required")
    @Valid
    private RequestInfo requestInfo;

    @JsonProperty("tenantId")
    private String tenantId;

    @JsonProperty("serviceCode")
    private List<String> serviceCode;

    @JsonProperty("ids")
    private List<String> ids;

    @JsonProperty("mobileNo")
    private String mobileNo;

    @JsonProperty("serviceRequestId")
    private String serviceRequestId;

    @JsonProperty("applicationStatus")
    private List<String> applicationStatus;
}
