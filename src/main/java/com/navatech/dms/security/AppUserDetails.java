package com.navatech.dms.security;

import com.navatech.dms.entity.AppDocumentStoreRole;
import com.navatech.dms.entity.AppUser;
import com.navatech.dms.enums.AppDocumentStoreRoleName;
import com.navatech.dms.enums.AppRoleName;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.stream.Collectors;

@Getter
public class AppUserDetails implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final String fullName;
    private final boolean enabled;
    private final Long domainId;
    private final String domainName;
    private final Set<AppRoleName> systemRoles;
    private final Map<Long, Set<AppDocumentStoreRoleName>> storePermissions;
    private final Collection<? extends GrantedAuthority> authorities;

    public AppUserDetails(AppUser user) {
        this.id = user.getId();
        this.email = user.getAppUserUniqueEmailId();
        this.password = user.getPassword();
        this.fullName = user.getAppUserFirstName() + " " + user.getAppUserLastName();
        this.enabled = user.isEnabled();
        this.domainId = user.getAppDomain() != null ? user.getAppDomain().getId() : null;
        this.domainName = user.getAppDomain() != null ? user.getAppDomain().getAppDomainUniqueName() : "Global";

        this.systemRoles = user.getRoles().stream()
                .map(r -> r.getRoleName())
                .collect(Collectors.toSet());

        Map<Long, Set<AppDocumentStoreRoleName>> perms = new HashMap<>();
        for (AppDocumentStoreRole sr : user.getDocumentStoreRoles()) {
            Long storeId = sr.getAppDocumentStore().getId();
            perms.computeIfAbsent(storeId, k -> new HashSet<>()).add(sr.getRoleName());
        }
        this.storePermissions = Collections.unmodifiableMap(perms);

        Set<GrantedAuthority> auths = new HashSet<>();
        for (AppRoleName role : systemRoles) {
            auths.add(new SimpleGrantedAuthority("ROLE_" + role.name()));
        }
        for (Map.Entry<Long, Set<AppDocumentStoreRoleName>> entry : storePermissions.entrySet()) {
            for (AppDocumentStoreRoleName srName : entry.getValue()) {
                auths.add(new SimpleGrantedAuthority("STORE_" + entry.getKey() + "_" + srName.name()));
            }
        }
        this.authorities = Collections.unmodifiableSet(auths);
    }

    public boolean isSuperUser() {
        return systemRoles.contains(AppRoleName.SUPERUSER);
    }

    public boolean hasStoreRole(Long storeId, AppDocumentStoreRoleName roleName) {
        if (isSuperUser()) {
            return true;
        }
        Set<AppDocumentStoreRoleName> roles = storePermissions.get(storeId);
        return roles != null && roles.contains(roleName);
    }

    public boolean canCreateInStore(Long storeId) {
        return hasStoreRole(storeId, AppDocumentStoreRoleName.DOC_CREATE);
    }

    public boolean canEditInStore(Long storeId) {
        return hasStoreRole(storeId, AppDocumentStoreRoleName.DOC_CREATE)
                || hasStoreRole(storeId, AppDocumentStoreRoleName.DOC_EDIT);
    }

    public boolean canViewInStore(Long storeId) {
        return hasStoreRole(storeId, AppDocumentStoreRoleName.DOC_CREATE)
                || hasStoreRole(storeId, AppDocumentStoreRoleName.DOC_VIEW);
    }

    public boolean canDeleteInStore(Long storeId) {
        return hasStoreRole(storeId, AppDocumentStoreRoleName.DOC_DELETE);
    }

    public List<Long> getAccessibleStoreIds() {
        return new ArrayList<>(storePermissions.keySet());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
