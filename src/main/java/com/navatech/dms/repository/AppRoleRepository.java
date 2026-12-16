package com.navatech.dms.repository;

import com.navatech.dms.entity.AppRole;
import com.navatech.dms.enums.AppRoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AppRoleRepository extends JpaRepository<AppRole, Long> {
    Optional<AppRole> findByRoleName(AppRoleName roleName);
}
