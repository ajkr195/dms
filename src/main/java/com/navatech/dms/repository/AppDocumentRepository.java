package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDocumentRepository extends JpaRepository<AppDocument, Long> {

    @EntityGraph(attributePaths = {
        "appDocumentType",
        "appDocumentType.appDocumentStore",
        "appDocumentType.appDocumentStore.appDomain",
        "uploadedBy"
    })
    Optional<AppDocument> findWithDetailsById(Long id);

    @Query("SELECT COUNT(d) FROM AppDocument d WHERE (:domainId IS NULL OR d.appDocumentType.appDocumentStore.appDomain.id = :domainId)")
    long countByDomainId(@Param("domainId") Long domainId);

    @Query("SELECT d.appDocumentType.appDocumentStore.appDocumentStoreUniqueName, COUNT(d) " +
           "FROM AppDocument d " +
           "WHERE (:domainId IS NULL OR d.appDocumentType.appDocumentStore.appDomain.id = :domainId) " +
           "GROUP BY d.appDocumentType.appDocumentStore.appDocumentStoreUniqueName")
    List<Object[]> countDocumentsPerStore(@Param("domainId") Long domainId);

    @EntityGraph(attributePaths = {
        "appDocumentType",
        "appDocumentType.appDocumentStore",
        "appDocumentType.appDocumentStore.appDomain",
        "uploadedBy"
    })
    @Query("SELECT d FROM AppDocument d " +
           "WHERE (:domainId IS NULL OR d.appDocumentType.appDocumentStore.appDomain.id = :domainId) " +
           "  AND (:storeId IS NULL OR d.appDocumentType.appDocumentStore.id = :storeId) " +
           "  AND (:typeId IS NULL OR d.appDocumentType.id = :typeId) " +
           "  AND (:accessibleStoreIds IS NULL OR d.appDocumentType.appDocumentStore.id IN :accessibleStoreIds) " +
           "  AND (:search IS NULL OR :search = '' " +
           "       OR LOWER(d.documentCode) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(d.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(COALESCE(d.description, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AppDocument> searchDocuments(@Param("domainId") Long domainId,
                                      @Param("storeId") Long storeId,
                                      @Param("typeId") Long typeId,
                                      @Param("accessibleStoreIds") List<Long> accessibleStoreIds,
                                      @Param("search") String search,
                                      Pageable pageable);
}
