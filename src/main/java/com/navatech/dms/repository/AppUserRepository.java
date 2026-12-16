package com.navatech.dms.repository;

import com.navatech.dms.entity.AppUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    @EntityGraph(attributePaths = {"appDomain", "roles", "documentStoreRoles", "documentStoreRoles.appDocumentStore"})
    Optional<AppUser> findWithPermissionsByAppUserUniqueEmailId(String email);

    @EntityGraph(attributePaths = {"appDomain", "roles", "documentStoreRoles", "documentStoreRoles.appDocumentStore"})
    Optional<AppUser> findWithPermissionsById(Long id);

    boolean existsByAppUserUniqueEmailId(String email);

    @Query("SELECT COUNT(u) FROM AppUser u WHERE (:domainId IS NULL OR u.appDomain.id = :domainId)")
    long countByDomainId(@Param("domainId") Long domainId);

    @Query("SELECT COUNT(u) FROM AppUser u WHERE u.enabled = true AND (:domainId IS NULL OR u.appDomain.id = :domainId)")
    long countEnabledByDomainId(@Param("domainId") Long domainId);

    @EntityGraph(attributePaths = {"appDomain", "roles", "documentStoreRoles", "documentStoreRoles.appDocumentStore"})
    @Query("SELECT u FROM AppUser u " +
           "WHERE (:domainId IS NULL OR u.appDomain.id = :domainId) " +
           "  AND (:enabled IS NULL OR u.enabled = :enabled) " +
           "  AND (:search IS NULL OR :search = '' " +
           "       OR LOWER(u.appUserUniqueEmailId) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(u.appUserFirstName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(u.appUserLastName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<AppUser> searchUsers(@Param("domainId") Long domainId,
                              @Param("enabled") Boolean enabled,
                              @Param("search") String search,
                              Pageable pageable);
}
