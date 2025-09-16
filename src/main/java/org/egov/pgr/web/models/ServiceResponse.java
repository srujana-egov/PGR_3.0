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
 * Response object for PGR service operations
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceResponse {

    @JsonProperty("ResponseInfo")
    @NotNull(message = "ResponseInfo is required")
    @Valid
    private ResponseInfo responseInfo;

    @JsonProperty("PGREntities")
    private List<ServiceWrapper> pgrEntities;
}
