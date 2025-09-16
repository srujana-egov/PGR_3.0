package org.egov.pgr.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.egov.pgr.repository.ServiceRepository;
import org.egov.pgr.repository.WorkflowRepository;
import org.egov.pgr.repository.entity.ServiceEntity;
import org.egov.pgr.repository.entity.WorkflowEntity;
import org.egov.pgr.service.ServiceService;
import org.egov.pgr.util.ResponseInfoFactory;
import org.egov.pgr.web.models.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServiceServiceImpl implements ServiceService {

    private final ServiceRepository serviceRepository;
    private final WorkflowRepository workflowRepository;
    private final ResponseInfoFactory responseInfoFactory;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public ServiceResponse createService(ServiceRequest serviceRequest) {
        log.info("Creating service request: {}", serviceRequest);
        
        ServiceWrapper pgrEntity = serviceRequest.getPgrEntity();
        List<ServiceWrapper> createdEntities = new ArrayList<>();
        
        org.egov.pgr.web.models.Service service = pgrEntity.getService();
        Workflow workflow = pgrEntity.getWorkflow();

        // Generate ID and service request ID
        String serviceId = UUID.randomUUID().toString();
        service.setId(serviceId);
        
        // Generate service request ID (format: PGR-{tenantId}-{timestamp}-{random})
        String serviceRequestId = generateServiceRequestId(service.getTenantId());
        service.setServiceRequestId(serviceRequestId);

        // Set audit details
        AuditDetails auditDetails = AuditDetails.builder()
                .createdBy(serviceRequest.getRequestInfo().getUserInfo().getId())
                .createdTime(LocalDateTime.now())
                .build();
        service.setAuditDetails(auditDetails);

        // Convert to entity and save
        ServiceEntity serviceEntity = convertToEntity(service, serviceRequest.getRequestInfo());
        serviceEntity = serviceRepository.save(serviceEntity);

        // Handle workflow if present
        if (workflow != null) {
            WorkflowEntity workflowEntity = convertWorkflowToEntity(workflow, serviceId, serviceRequest.getRequestInfo());
            workflowRepository.save(workflowEntity);
        }

        // Convert back to model
        ServiceWrapper createdEntity = ServiceWrapper.builder()
                .service(convertToModel(serviceEntity))
                .workflow(workflow)
                .build();
        createdEntities.add(createdEntity);

        return ServiceResponse.builder()
                .responseInfo(responseInfoFactory.createResponseInfoFromRequestInfo(serviceRequest.getRequestInfo(), true))
                .pgrEntities(createdEntities)
                .build();
    }

    @Override
    @Transactional
    public ServiceResponse updateService(ServiceRequest serviceRequest) {
        log.info("Updating service request: {}", serviceRequest);
        
        ServiceWrapper pgrEntity = serviceRequest.getPgrEntity();
        List<ServiceWrapper> updatedEntities = new ArrayList<>();
        
        org.egov.pgr.web.models.Service service = pgrEntity.getService();
        Workflow workflow = pgrEntity.getWorkflow();

        // Find existing service
        ServiceEntity existingEntity = serviceRepository.findById(service.getId())
                .orElseThrow(() -> new RuntimeException("Service not found with id: " + service.getId()));

        // Update audit details
        AuditDetails auditDetails = existingEntity.getCreatedBy() != null ? 
                AuditDetails.builder()
                        .createdBy(existingEntity.getCreatedBy())
                        .createdTime(existingEntity.getCreatedTime())
                        .lastModifiedBy(serviceRequest.getRequestInfo().getUserInfo().getId())
                        .lastModifiedTime(LocalDateTime.now())
                        .build() :
                AuditDetails.builder()
                        .lastModifiedBy(serviceRequest.getRequestInfo().getUserInfo().getId())
                        .lastModifiedTime(LocalDateTime.now())
                        .build();
        service.setAuditDetails(auditDetails);

        // Convert to entity and save
        ServiceEntity serviceEntity = convertToEntity(service, serviceRequest.getRequestInfo());
        serviceEntity = serviceRepository.save(serviceEntity);

        // Handle workflow if present
        if (workflow != null) {
            WorkflowEntity workflowEntity = convertWorkflowToEntity(workflow, service.getId(), serviceRequest.getRequestInfo());
            workflowRepository.save(workflowEntity);
        }

        // Convert back to model
        ServiceWrapper updatedEntity = ServiceWrapper.builder()
                .service(convertToModel(serviceEntity))
                .workflow(workflow)
                .build();
        updatedEntities.add(updatedEntity);

        return ServiceResponse.builder()
                .responseInfo(responseInfoFactory.createResponseInfoFromRequestInfo(serviceRequest.getRequestInfo(), true))
                .pgrEntities(updatedEntities)
                .build();
    }

    @Override
    public ServiceResponse searchServices(ServiceSearchRequest searchRequest) {
        log.info("Searching services with criteria: {}", searchRequest);
        
        String tenantId = searchRequest.getTenantId();
        List<String> serviceCodes = searchRequest.getServiceCode();
        List<String> ids = searchRequest.getIds();
        String mobileNo = searchRequest.getMobileNo();
        String serviceRequestId = searchRequest.getServiceRequestId();
        List<String> applicationStatuses = searchRequest.getApplicationStatus();

        List<ServiceEntity> serviceEntities = serviceRepository.searchServices(
                tenantId, serviceCodes, ids, mobileNo, serviceRequestId, applicationStatuses);

        List<ServiceWrapper> pgrEntities = serviceEntities.stream()
                .map(entity -> {
                    org.egov.pgr.web.models.Service service = convertToModel(entity);
                    // Get workflow for this service
                    List<WorkflowEntity> workflowEntities = workflowRepository.findByServiceIdOrderByCreatedTimeDesc(entity.getId());
                    Workflow workflow = null;
                    if (!CollectionUtils.isEmpty(workflowEntities)) {
                        workflow = convertWorkflowToModel(workflowEntities.get(0));
                    }
                    
                    return ServiceWrapper.builder()
                            .service(service)
                            .workflow(workflow)
                            .build();
                })
                .collect(Collectors.toList());

        return ServiceResponse.builder()
                .responseInfo(responseInfoFactory.createResponseInfoFromRequestInfo(searchRequest.getRequestInfo(), true))
                .pgrEntities(pgrEntities)
                .build();
    }

    private String generateServiceRequestId(String tenantId) {
        long timestamp = System.currentTimeMillis();
        String random = UUID.randomUUID().toString().substring(0, 8);
        return String.format("PGR-%s-%d-%s", tenantId, timestamp, random);
    }

    private ServiceEntity convertToEntity(org.egov.pgr.web.models.Service service, RequestInfo requestInfo) {
        try {
            return ServiceEntity.builder()
                    .id(service.getId())
                    .tenantId(service.getTenantId())
                    .serviceCode(service.getServiceCode())
                    .serviceRequestId(service.getServiceRequestId())
                    .description(service.getDescription())
                    .accountId(service.getAccountId())
                    .applicationStatus(service.getApplicationStatus())
                    .source(service.getSource())
                    .additionalDetail(service.getAdditionalDetail() != null ? 
                            objectMapper.writeValueAsString(service.getAdditionalDetail()) : null)
                    .citizenId(service.getCitizen() != null ? service.getCitizen().getId() : null)
                    .citizenName(service.getCitizen() != null ? service.getCitizen().getName() : null)
                    .citizenMobile(service.getCitizen() != null ? service.getCitizen().getMobileNumber() : null)
                    .citizenEmail(service.getCitizen() != null ? service.getCitizen().getEmailId() : null)
                    .addressId(service.getAddress() != null ? service.getAddress().getId() : null)
                    .addressDetail(service.getAddress() != null ? 
                            objectMapper.writeValueAsString(service.getAddress()) : null)
                    .latitude(service.getAddress() != null ? service.getAddress().getLatitude() : null)
                    .longitude(service.getAddress() != null ? service.getAddress().getLongitude() : null)
                    .createdBy(requestInfo.getUserInfo().getId())
                    .lastModifiedBy(requestInfo.getUserInfo().getId())
                    .build();
        } catch (JsonProcessingException e) {
            log.error("Error converting service to entity", e);
            throw new RuntimeException("Error processing service data", e);
        }
    }

    private org.egov.pgr.web.models.Service convertToModel(ServiceEntity entity) {
        try {
            org.egov.pgr.web.models.Service.ServiceBuilder builder = org.egov.pgr.web.models.Service.builder()
                    .id(entity.getId())
                    .tenantId(entity.getTenantId())
                    .serviceCode(entity.getServiceCode())
                    .serviceRequestId(entity.getServiceRequestId())
                    .description(entity.getDescription())
                    .accountId(entity.getAccountId())
                    .applicationStatus(entity.getApplicationStatus())
                    .source(entity.getSource());

            // Parse additional detail
            if (entity.getAdditionalDetail() != null) {
                builder.additionalDetail(objectMapper.readValue(entity.getAdditionalDetail(), Object.class));
            }

            // Build citizen info
            if (entity.getCitizenId() != null) {
                builder.citizen(UserInfo.builder()
                        .id(entity.getCitizenId())
                        .name(entity.getCitizenName())
                        .mobileNumber(entity.getCitizenMobile())
                        .emailId(entity.getCitizenEmail())
                        .build());
            }

            // Build address info
            if (entity.getAddressId() != null || entity.getAddressDetail() != null) {
                Address address = Address.builder()
                        .id(entity.getAddressId())
                        .latitude(entity.getLatitude())
                        .longitude(entity.getLongitude())
                        .build();
                
                if (entity.getAddressDetail() != null) {
                    Address addressDetail = objectMapper.readValue(entity.getAddressDetail(), Address.class);
                    // Merge the parsed address detail with the basic address
                    address = Address.builder()
                            .id(addressDetail.getId() != null ? addressDetail.getId() : entity.getAddressId())
                            .tenantId(addressDetail.getTenantId())
                            .doorNo(addressDetail.getDoorNo())
                            .latitude(addressDetail.getLatitude() != null ? addressDetail.getLatitude() : entity.getLatitude())
                            .longitude(addressDetail.getLongitude() != null ? addressDetail.getLongitude() : entity.getLongitude())
                            .addressId(addressDetail.getAddressId())
                            .addressNumber(addressDetail.getAddressNumber())
                            .type(addressDetail.getType())
                            .addressLine1(addressDetail.getAddressLine1())
                            .addressLine2(addressDetail.getAddressLine2())
                            .landmark(addressDetail.getLandmark())
                            .city(addressDetail.getCity())
                            .pincode(addressDetail.getPincode())
                            .detail(addressDetail.getDetail())
                            .build();
                }
                builder.address(address);
            }

            // Build audit details
            builder.auditDetails(AuditDetails.builder()
                    .createdBy(entity.getCreatedBy())
                    .lastModifiedBy(entity.getLastModifiedBy())
                    .createdTime(entity.getCreatedTime())
                    .lastModifiedTime(entity.getLastModifiedTime())
                    .build());

            return builder.build();
        } catch (JsonProcessingException e) {
            log.error("Error converting entity to service", e);
            throw new RuntimeException("Error processing service data", e);
        }
    }

    private WorkflowEntity convertWorkflowToEntity(Workflow workflow, String serviceId, RequestInfo requestInfo) {
        try {
            return WorkflowEntity.builder()
                    .serviceId(serviceId)
                    .action(workflow.getAction())
                    .assignes(workflow.getAssignes() != null ? 
                            objectMapper.writeValueAsString(workflow.getAssignes()) : null)
                    .comments(workflow.getComments())
                    .verificationDocuments(workflow.getVarificationDocuments() != null ? 
                            objectMapper.writeValueAsString(workflow.getVarificationDocuments()) : null)
                    .createdBy(requestInfo.getUserInfo().getId())
                    .lastModifiedBy(requestInfo.getUserInfo().getId())
                    .build();
        } catch (JsonProcessingException e) {
            log.error("Error converting workflow to entity", e);
            throw new RuntimeException("Error processing workflow data", e);
        }
    }

    private Workflow convertWorkflowToModel(WorkflowEntity entity) {
        try {
            Workflow.WorkflowBuilder builder = Workflow.builder()
                    .id(entity.getId())
                    .action(entity.getAction())
                    .comments(entity.getComments());

            if (entity.getAssignes() != null) {
                builder.assignes(objectMapper.readValue(entity.getAssignes(), 
                        objectMapper.getTypeFactory().constructCollectionType(List.class, String.class)));
            }

            if (entity.getVerificationDocuments() != null) {
                builder.varificationDocuments(objectMapper.readValue(entity.getVerificationDocuments(),
                        objectMapper.getTypeFactory().constructCollectionType(List.class, Document.class)));
            }

            return builder.build();
        } catch (JsonProcessingException e) {
            log.error("Error converting workflow entity to model", e);
            throw new RuntimeException("Error processing workflow data", e);
        }
    }
}
