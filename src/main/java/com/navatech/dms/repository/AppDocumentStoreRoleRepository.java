package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDocumentStoreRole;
import com.navatech.dms.enums.AppDocumentStoreRoleName;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDocumentStoreRoleRepository extends JpaRepository<AppDocumentStoreRole, Long> {

    Optional<AppDocumentStoreRole> findByAppDocumentStoreIdAndRoleName(Long storeId, AppDocumentStoreRoleName roleName);

    @EntityGraph(attributePaths = {"appDocumentStore", "appDocumentStore.appDomain"})
    @Query("SELECT sr FROM AppDocumentStoreRole sr WHERE (:domainId IS NULL OR sr.appDocumentStore.appDomain.id = :domainId) ORDER BY sr.appDocumentStore.appDocumentStoreUniqueName, sr.roleName")
    List<AppDocumentStoreRole> findAllByDomainId(@Param("domainId") Long domainId);
}
