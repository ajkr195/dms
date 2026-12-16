package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDocumentStore;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AppDocumentStoreRepository extends JpaRepository<AppDocumentStore, Long> {

    @EntityGraph(attributePaths = {"appDomain"})
    Optional<AppDocumentStore> findWithDomainById(Long id);

    @EntityGraph(attributePaths = {"appDomain"})
    List<AppDocumentStore> findByAppDomainId(Long domainId);

    boolean existsByAppDocumentStoreUniqueName(String uniqueName);

    long countByAppDomainId(Long domainId);

    @EntityGraph(attributePaths = {"appDomain"})
    @Query("SELECT s FROM AppDocumentStore s " +
           "WHERE (:domainId IS NULL OR s.appDomain.id = :domainId) " +
           "  AND (:search IS NULL OR :search = '' " +
           "       OR LOWER(s.appDocumentStoreUniqueName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(COALESCE(s.appDocumentStoreDescription, '')) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AppDocumentStore> searchStores(@Param("domainId") Long domainId,
                                        @Param("search") String search,
                                        Pageable pageable);
}
