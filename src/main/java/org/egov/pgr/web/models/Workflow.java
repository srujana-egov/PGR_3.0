package org.egov.pgr.web.models;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Workflow object to capture workflow details
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Workflow {

    @JsonProperty("id")
    private String id;

    @JsonProperty("action")
    @Size(min = 1, max = 64, message = "action must be between 1 and 64 characters")
    private String action;

    @JsonProperty("assignes")
    private List<String> assignes;

    @JsonProperty("comments")
    @Size(min = 1, max = 64, message = "comments must be between 1 and 64 characters")
    private String comments;

    @JsonProperty("varificationDocuments")
    private List<Document> varificationDocuments;
}
