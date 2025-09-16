package org.egov.pgr.web.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Wrapper object containing Service and Workflow objects
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceWrapper {

    @JsonProperty("service")
    @NotNull(message = "service is required")
    @Valid
    private Service service;

    @JsonProperty("workflow")
    @Valid
    private Workflow workflow;
}
