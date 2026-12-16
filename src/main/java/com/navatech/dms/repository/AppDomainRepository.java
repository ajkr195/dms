package com.navatech.dms.repository;

import com.navatech.dms.entity.AppDomain;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AppDomainRepository extends JpaRepository<AppDomain, Long> {

    Optional<AppDomain> findByAppDomainUniqueName(String appDomainUniqueName);

    boolean existsByAppDomainUniqueName(String appDomainUniqueName);

    @Query("SELECT d FROM AppDomain d " +
           "WHERE (:search IS NULL OR :search = '' " +
           "       OR LOWER(d.appDomainUniqueName) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(d.appDomainLocation) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "       OR LOWER(COALESCE(d.appDomainDescription, '')) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "  AND (:location IS NULL OR :location = '' OR LOWER(d.appDomainLocation) = LOWER(:location))")
    Page<AppDomain> searchDomains(@Param("search") String search,
                                  @Param("location") String location,
                                  Pageable pageable);
}
