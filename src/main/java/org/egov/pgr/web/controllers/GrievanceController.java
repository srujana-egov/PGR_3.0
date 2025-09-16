package org.egov.pgr.web.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egov.pgr.service.ServiceService;
import org.egov.pgr.web.models.ServiceRequest;
import org.egov.pgr.web.models.ServiceResponse;
import org.egov.pgr.web.models.ServiceSearchRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for PGR service operations
 */
@RestController
@RequestMapping("/requests")
@RequiredArgsConstructor
@Slf4j
public class ServiceController {

    private final ServiceService serviceService;

    /**
     * Create service requests
     * POST /requests/_create
     */
    @PostMapping("/_create")
    public ResponseEntity<ServiceResponse> createService(@Valid @RequestBody ServiceRequest serviceRequest) {
        log.info("Received create service request");
        try {
            ServiceResponse response = serviceService.createService(serviceRequest);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            log.error("Error creating service request", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Update service requests
     * POST /requests/_update
     */
    @PostMapping("/_update")
    public ResponseEntity<ServiceResponse> updateService(@Valid @RequestBody ServiceRequest serviceRequest) {
        log.info("Received update service request");
        try {
            ServiceResponse response = serviceService.updateService(serviceRequest);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            log.error("Error updating service request", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }

    /**
     * Search service requests
     * POST /requests/_search
     */
    @PostMapping("/_search")
    public ResponseEntity<ServiceResponse> searchServices(@Valid @RequestBody ServiceSearchRequest searchRequest) {
        log.info("Received search service request");
        try {
            ServiceResponse response = serviceService.searchServices(searchRequest);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            log.error("Error searching service requests", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
