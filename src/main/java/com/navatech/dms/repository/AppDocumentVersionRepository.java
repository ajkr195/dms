package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDocumentVersion;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDocumentVersionRepository extends JpaRepository<AppDocumentVersion, Long> {

    @EntityGraph(attributePaths = {"propertyValues", "propertyValues.typeProperty"})
    List<AppDocumentVersion> findWithPropertiesByAppDocumentIdOrderByVersionNumberDesc(Long documentId);

    @EntityGraph(attributePaths = {"appDocument", "appDocument.appDocumentType", "appDocument.appDocumentType.appDocumentStore", "propertyValues", "propertyValues.typeProperty"})
    Optional<AppDocumentVersion> findWithDocumentById(Long versionId);

    @Query("SELECT COUNT(v) FROM AppDocumentVersion v WHERE (:domainId IS NULL OR v.appDocument.appDocumentType.appDocumentStore.appDomain.id = :domainId)")
    long countByDomainId(@Param("domainId") Long domainId);
}
