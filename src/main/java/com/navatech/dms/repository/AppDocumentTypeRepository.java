package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDocumentTypeRepository extends JpaRepository<AppDocumentType, Long> {

    @EntityGraph(attributePaths = {"appDocumentStore", "appDocumentStore.appDomain"})
    Optional<AppDocumentType> findWithStoreAndDomainById(Long id);

    @EntityGraph(attributePaths = {"appDocumentStore", "appDocumentStore.appDomain"})
    List<AppDocumentType> findByAppDocumentStoreId(Long storeId);

    @EntityGraph(attributePaths = {"appDocumentStore", "appDocumentStore.appDomain"})
    @Query("SELECT t FROM AppDocumentType t WHERE (:domainId IS NULL OR t.appDocumentStore.appDomain.id = :domainId)")
    List<AppDocumentType> findAllByDomainId(@Param("domainId") Long domainId);

    boolean existsByAppDocumentTypeUniquename(String uniqueName);

    @Query("SELECT COUNT(t) FROM AppDocumentType t WHERE (:domainId IS NULL OR t.appDocumentStore.appDomain.id = :domainId)")
    long countByDomainId(@Param("domainId") Long domainId);

    @EntityGraph(attributePaths = {"appDocumentStore", "appDocumentStore.appDomain"})
    @Query("SELECT t FROM AppDocumentType t " +
           "WHERE (:domainId IS NULL OR t.appDocumentStore.appDomain.id = :domainId) " +
           "  AND (:storeId IS NULL OR t.appDocumentStore.id = :storeId) " +
           "  AND (:search IS NULL OR :search = '' " +
           "       OR LOWER(t.appDocumentTypeUniquename) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(COALESCE(t.appDocumentTypeDescription, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AppDocumentType> searchTypes(@Param("domainId") Long domainId,
                                      @Param("storeId") Long storeId,
                                      @Param("search") String search,
                                      Pageable pageable);
}
