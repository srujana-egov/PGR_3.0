package org.egov.pgr.repository;

import org.egov.pgr.repository.entity.ServiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServiceRepository extends JpaRepository<ServiceEntity, String> {

    List<ServiceEntity> findByTenantId(String tenantId);

    Optional<ServiceEntity> findByServiceRequestId(String serviceRequestId);

    List<ServiceEntity> findByTenantIdAndServiceCodeIn(String tenantId, List<String> serviceCodes);

    List<ServiceEntity> findByIdIn(List<String> ids);

    @Query("SELECT s FROM ServiceEntity s WHERE s.tenantId = :tenantId AND s.citizenMobile = :mobileNo")
    List<ServiceEntity> findByTenantIdAndMobileNo(@Param("tenantId") String tenantId, @Param("mobileNo") String mobileNo);

    List<ServiceEntity> findByTenantIdAndApplicationStatusIn(String tenantId, List<String> applicationStatuses);

    @Query("SELECT s FROM ServiceEntity s WHERE s.tenantId = :tenantId " +
           "AND (:serviceCodes IS NULL OR s.serviceCode IN :serviceCodes) " +
           "AND (:ids IS NULL OR s.id IN :ids) " +
           "AND (:mobileNo IS NULL OR s.citizenMobile = :mobileNo) " +
           "AND (:serviceRequestId IS NULL OR s.serviceRequestId = :serviceRequestId) " +
           "AND (:applicationStatuses IS NULL OR s.applicationStatus IN :applicationStatuses) " +
           "ORDER BY s.createdTime DESC")
    List<ServiceEntity> searchServices(@Param("tenantId") String tenantId,
                                      @Param("serviceCodes") List<String> serviceCodes,
                                      @Param("ids") List<String> ids,
                                      @Param("mobileNo") String mobileNo,
                                      @Param("serviceRequestId") String serviceRequestId,
                                      @Param("applicationStatuses") List<String> applicationStatuses);
}