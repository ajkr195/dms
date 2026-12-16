package com.navatech.dms.service;

import com.navatech.dms.dto.AppUserDto;
import com.navatech.dms.dto.UserRegistrationDto;
import com.navatech.dms.entity.AppDocumentStoreRole;
import com.navatech.dms.entity.AppDomain;
import com.navatech.dms.entity.AppRole;
import com.navatech.dms.entity.AppUser;
import com.navatech.dms.enums.AppRoleName;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.exception.ResourceNotFoundException;
import com.navatech.dms.repository.AppDocumentStoreRoleRepository;
import com.navatech.dms.repository.AppDomainRepository;
import com.navatech.dms.repository.AppRoleRepository;
import com.navatech.dms.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AppUserService {

    private final AppUserRepository userRepository;
    private final AppDomainRepository domainRepository;
    private final AppRoleRepository roleRepository;
    private final AppDocumentStoreRoleRepository storeRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailNotificationService emailNotificationService;

    @Transactional
    public AppUserDto registerNewUser(UserRegistrationDto dto) {
        String email = dto.getAppUserUniqueEmailId().trim().toLowerCase();
        if (userRepository.existsByAppUserUniqueEmailId(email)) {
            throw new BusinessValidationException("Email ID is already registered: " + email);
        }

        AppDomain domain = domainRepository.findById(dto.getAppDomainId())
                .orElseThrow(() -> new ResourceNotFoundException("Selected domain not found"));

        AppRole guestRole = roleRepository.findByRoleName(AppRoleName.GUEST)
                .orElseThrow(() -> new ResourceNotFoundException("Default GUEST role not configured"));

        AppUser user = AppUser.builder()
                .appUserUniqueEmailId(email)
                .password(passwordEncoder.encode(dto.getPassword()))
                .appUserFirstName(dto.getAppUserFirstName().trim())
                .appUserLastName(dto.getAppUserLastName().trim())
                .appUserAddress(dto.getAppUserAddress())
                .enabled(false)
                .appDomain(domain)
                .roles(new HashSet<>(Set.of(guestRole)))
                .build();

        AppUser saved = userRepository.save(user);
        emailNotificationService.sendEmail(
                email,
                "NavaTech DMS - Registration Received (Pending Activation)",
                "Hello " + saved.getAppUserFirstName() + ", your account has been created and is awaiting SuperUser activation."
        );
        return toDto(saved);
    }

    @Transactional(readOnly = true)
    public Page<AppUserDto> searchUsers(Long domainId, Boolean enabled, String search, Pageable pageable) {
        return userRepository.searchUsers(domainId, enabled, search, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public AppUserDto getById(Long id) {
        AppUser user = userRepository.findWithPermissionsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));
        return toDto(user);
    }

    @Transactional
    public AppUserDto createBySuperUser(AppUserDto dto) {
        String email = dto.getAppUserUniqueEmailId().trim().toLowerCase();
        if (userRepository.existsByAppUserUniqueEmailId(email)) {
            throw new BusinessValidationException("Email ID already exists: " + email);
        }
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            throw new BusinessValidationException("Password is required when creating a user");
        }

        AppUser user = AppUser.builder()
                .appUserUniqueEmailId(email)
                .password(passwordEncoder.encode(dto.getPassword()))
                .appUserFirstName(dto.getAppUserFirstName().trim())
                .appUserLastName(dto.getAppUserLastName().trim())
                .appUserAddress(dto.getAppUserAddress())
                .enabled(dto.isEnabled())
                .build();

        applyRelationships(user, dto);
        return toDto(userRepository.save(user));
    }

    @Transactional
    public AppUserDto updateBySuperUser(Long id, AppUserDto dto) {
        AppUser user = userRepository.findWithPermissionsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + id));

        boolean wasEnabled = user.isEnabled();
        String email = dto.getAppUserUniqueEmailId().trim().toLowerCase();
        if (!user.getAppUserUniqueEmailId().equalsIgnoreCase(email)
                && userRepository.existsByAppUserUniqueEmailId(email)) {
            throw new BusinessValidationException("Email ID already exists: " + email);
        }

        user.setAppUserUniqueEmailId(email);
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        user.setAppUserFirstName(dto.getAppUserFirstName().trim());
        user.setAppUserLastName(dto.getAppUserLastName().trim());
        user.setAppUserAddress(dto.getAppUserAddress());
        user.setEnabled(dto.isEnabled());

        applyRelationships(user, dto);
        AppUser saved = userRepository.save(user);

        if (!wasEnabled && saved.isEnabled()) {
            emailNotificationService.sendEmail(
                    saved.getAppUserUniqueEmailId(),
                    "NavaTech DMS - Account Activated",
                    "Hello " + saved.getAppUserFirstName() + ", your NavaTech DMS account has been enabled by a SuperUser."
            );
        }
        return toDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }

    private void applyRelationships(AppUser user, AppUserDto dto) {
        if (dto.getAppDomainId() != null) {
            AppDomain domain = domainRepository.findById(dto.getAppDomainId())
                    .orElseThrow(() -> new ResourceNotFoundException("Domain not found"));
            user.setAppDomain(domain);
        } else {
            user.setAppDomain(null);
        }

        Set<AppRole> roles = new HashSet<>();
        if (dto.getRoles() != null && !dto.getRoles().isEmpty()) {
            for (String roleStr : dto.getRoles()) {
                AppRoleName roleName = AppRoleName.valueOf(roleStr);
                AppRole role = roleRepository.findByRoleName(roleName)
                        .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleStr));
                roles.add(role);
            }
        } else {
            roleRepository.findByRoleName(AppRoleName.GUEST).ifPresent(roles::add);
        }
        user.setRoles(roles);

        Set<AppDocumentStoreRole> storeRoles = new HashSet<>();
        if (dto.getStoreRoleIds() != null && !dto.getStoreRoleIds().isEmpty()) {
            storeRoles.addAll(storeRoleRepository.findAllById(dto.getStoreRoleIds()));
        }
        user.setDocumentStoreRoles(storeRoles);
    }

    private AppUserDto toDto(AppUser entity) {
        List<String> roleNames = entity.getRoles().stream()
                .map(r -> r.getRoleName().name())
                .sorted()
                .toList();
        List<Long> storeRoleIds = entity.getDocumentStoreRoles().stream()
                .map(AppDocumentStoreRole::getId)
                .toList();
        List<String> storeRoleLabels = entity.getDocumentStoreRoles().stream()
                .map(sr -> sr.getAppDocumentStore().getAppDocumentStoreUniqueName() + " [" + sr.getRoleName().name() + "]")
                .sorted()
                .toList();

        return AppUserDto.builder()
                .id(entity.getId())
                .appUserUniqueEmailId(entity.getAppUserUniqueEmailId())
                .appUserFirstName(entity.getAppUserFirstName())
                .appUserLastName(entity.getAppUserLastName())
                .appUserAddress(entity.getAppUserAddress())
                .enabled(entity.isEnabled())
                .appDomainId(entity.getAppDomain() != null ? entity.getAppDomain().getId() : null)
                .appDomainUniqueName(entity.getAppDomain() != null ? entity.getAppDomain().getAppDomainUniqueName() : "All Domains")
                .roles(roleNames)
                .storeRoleIds(storeRoleIds)
                .storeRoleLabels(storeRoleLabels)
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
