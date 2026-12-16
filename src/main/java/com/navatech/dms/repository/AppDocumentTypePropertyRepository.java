package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDocumentTypeProperty;
import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDocumentTypePropertyRepository extends JpaRepository<AppDocumentTypeProperty, Long> {

    @EntityGraph(attributePaths = {"appDocumentType", "appDocumentType.appDocumentStore", "appDocumentType.appDocumentStore.appDomain"})
    Optional<AppDocumentTypeProperty> findWithHierarchyById(Long id);

    List<AppDocumentTypeProperty> findByAppDocumentTypeIdOrderByIdAsc(Long typeId);

    boolean existsByAppDocumentTypePropertyUniqueName(String uniqueName);

    @Query("SELECT COUNT(p) FROM AppDocumentTypeProperty p WHERE (:domainId IS NULL OR p.appDocumentType.appDocumentStore.appDomain.id = :domainId)")
    long countByDomainId(@Param("domainId") Long domainId);

    @EntityGraph(attributePaths = {"appDocumentType", "appDocumentType.appDocumentStore", "appDocumentType.appDocumentStore.appDomain"})
    @Query("SELECT p FROM AppDocumentTypeProperty p " +
           "WHERE (:domainId IS NULL OR p.appDocumentType.appDocumentStore.appDomain.id = :domainId) " +
           "  AND (:typeId IS NULL OR p.appDocumentType.id = :typeId) " +
           "  AND (:propType IS NULL OR p.appDocumentTypePropertyType = :propType) " +
           "  AND (:required IS NULL OR p.appDocumentTypePropertyRequired = :required) " +
           "  AND (:search IS NULL OR :search = '' " +
           "       OR LOWER(p.appDocumentTypePropertyUniqueName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(COALESCE(p.appDocumentTypePropertyDescription, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AppDocumentTypeProperty> searchProperties(@Param("domainId") Long domainId,
                                                   @Param("typeId") Long typeId,
                                                   @Param("propType") AppDocumentTypePropertyType propType,
                                                   @Param("required") AppDocumentTypePropertyRequired required,
                                                   @Param("search") String search,
                                                   Pageable pageable);
}
