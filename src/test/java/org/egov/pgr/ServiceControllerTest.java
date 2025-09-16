package org.egov.pgr;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.egov.pgr.web.controllers.ServiceController;
import org.egov.pgr.web.models.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ServiceController.class)
@Import(org.egov.pgr.util.ResponseInfoFactory.class)
class ServiceControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private org.egov.pgr.service.ServiceService serviceService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testCreateService() throws Exception {
        // Given
        ServiceRequest serviceRequest = createSampleServiceRequest();
        ServiceResponse serviceResponse = createSampleServiceResponse();
        
        when(serviceService.createService(any(ServiceRequest.class))).thenReturn(serviceResponse);

        // When & Then
        mockMvc.perform(post("/requests/_create")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(serviceRequest)))
                .andExpect(status().isAccepted())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ResponseInfo.status").value("successful"));
    }

    @Test
    void testSearchServices() throws Exception {
        // Given
        ServiceSearchRequest searchRequest = createSampleSearchRequest();
        ServiceResponse serviceResponse = createSampleServiceResponse();
        
        when(serviceService.searchServices(any(ServiceSearchRequest.class))).thenReturn(serviceResponse);

        // When & Then
        mockMvc.perform(post("/requests/_search")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(searchRequest)))
                .andExpect(status().isAccepted())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.ResponseInfo.status").value("successful"));
    }

    private ServiceRequest createSampleServiceRequest() {
        UserInfo userInfo = UserInfo.builder()
                .id("user123")
                .name("Test User")
                .mobileNumber("9876543210")
                .build();

        RequestInfo requestInfo = RequestInfo.builder()
                .apiId("pgr-service")
                .ver("1.0")
                .ts(System.currentTimeMillis())
                .action("create")
                .userInfo(userInfo)
                .build();

        Service service = Service.builder()
                .tenantId("pb.amritsar")
                .serviceCode("PGR001")
                .description("Test grievance")
                .source("web")
                .citizen(userInfo)
                .build();

        ServiceWrapper pgrEntity = ServiceWrapper.builder()
                .service(service)
                .build();

        return ServiceRequest.builder()
                .requestInfo(requestInfo)
                .pgrEntity(pgrEntity)
                .build();
    }

    private ServiceSearchRequest createSampleSearchRequest() {
        UserInfo userInfo = UserInfo.builder()
                .id("user123")
                .name("Test User")
                .mobileNumber("9876543210")
                .build();

        RequestInfo requestInfo = RequestInfo.builder()
                .apiId("pgr-service")
                .ver("1.0")
                .ts(System.currentTimeMillis())
                .action("search")
                .userInfo(userInfo)
                .build();

        return ServiceSearchRequest.builder()
                .requestInfo(requestInfo)
                .tenantId("pb.amritsar")
                .build();
    }

    private ServiceResponse createSampleServiceResponse() {
        ResponseInfo responseInfo = ResponseInfo.builder()
                .apiId("pgr-service")
                .ver("1.0")
                .ts(System.currentTimeMillis())
                .status("successful")
                .build();

        Service service = Service.builder()
                .id("service123")
                .tenantId("pb.amritsar")
                .serviceCode("PGR001")
                .serviceRequestId("PGR-pb.amritsar-1234567890-abc123")
                .description("Test grievance")
                .source("web")
                .build();

        ServiceWrapper pgrEntity = ServiceWrapper.builder()
                .service(service)
                .build();

        return ServiceResponse.builder()
                .responseInfo(responseInfo)
                .pgrEntities(Collections.singletonList(pgrEntity))
                .build();
    }
}
