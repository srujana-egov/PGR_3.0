package org.egov.pgr.service;

import org.egov.pgr.web.models.ServiceRequest;
import org.egov.pgr.web.models.ServiceResponse;
import org.egov.pgr.web.models.ServiceSearchRequest;

/**
 * Service interface for PGR service operations
 */
public interface ServiceService {

    /**
     * Create new service requests
     * @param serviceRequest The service request to create
     * @return ServiceResponse containing created services
     */
    ServiceResponse createService(ServiceRequest serviceRequest);

    /**
     * Update existing service requests
     * @param serviceRequest The service request to update
     * @return ServiceResponse containing updated services
     */
    ServiceResponse updateService(ServiceRequest serviceRequest);

    /**
     * Search service requests based on criteria
     * @param searchRequest The search criteria
     * @return ServiceResponse containing matching services
     */
    ServiceResponse searchServices(ServiceSearchRequest searchRequest);
}
