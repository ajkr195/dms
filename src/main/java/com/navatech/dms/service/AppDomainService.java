package com.navatech.dms.service;

import com.navatech.dms.dto.AppDomainDto;
import com.navatech.dms.entity.AppDomain;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.exception.ResourceNotFoundException;
import com.navatech.dms.repository.AppDomainRepository;
import com.navatech.dms.repository.AppDocumentStoreRepository;
import com.navatech.dms.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppDomainService {

    private final AppDomainRepository domainRepository;
    private final AppDocumentStoreRepository storeRepository;
    private final AppUserRepository userRepository;

    @Transactional(readOnly = true)
    public List<AppDomainDto> findAllDomains() {
        return domainRepository.findAll().stream()
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<AppDomainDto> searchDomains(String search, String location, Pageable pageable) {
        return domainRepository.searchDomains(search, location, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public AppDomainDto getById(Long id) {
        AppDomain domain = domainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Domain not found with ID: " + id));
        return toDto(domain);
    }

    @Transactional
    public AppDomainDto create(AppDomainDto dto) {
        if (domainRepository.existsByAppDomainUniqueName(dto.getAppDomainUniqueName().trim())) {
            throw new BusinessValidationException("Domain unique name already exists: " + dto.getAppDomainUniqueName());
        }
        AppDomain domain = AppDomain.builder()
                .appDomainUniqueName(dto.getAppDomainUniqueName().trim())
                .appDomainLocation(dto.getAppDomainLocation().trim())
                .appDomainDescription(dto.getAppDomainDescription())
                .build();
        return toDto(domainRepository.save(domain));
    }

    @Transactional
    public AppDomainDto update(Long id, AppDomainDto dto) {
        AppDomain domain = domainRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Domain not found with ID: " + id));

        String newName = dto.getAppDomainUniqueName().trim();
        if (!domain.getAppDomainUniqueName().equalsIgnoreCase(newName)
                && domainRepository.existsByAppDomainUniqueName(newName)) {
            throw new BusinessValidationException("Domain unique name already exists: " + newName);
        }

        domain.setAppDomainUniqueName(newName);
        domain.setAppDomainLocation(dto.getAppDomainLocation().trim());
        domain.setAppDomainDescription(dto.getAppDomainDescription());
        return toDto(domainRepository.save(domain));
    }

    @Transactional
    public void delete(Long id) {
        if (!domainRepository.existsById(id)) {
            throw new ResourceNotFoundException("Domain not found with ID: " + id);
        }
        domainRepository.deleteById(id);
    }

    private AppDomainDto toDto(AppDomain entity) {
        return AppDomainDto.builder()
                .id(entity.getId())
                .appDomainUniqueName(entity.getAppDomainUniqueName())
                .appDomainLocation(entity.getAppDomainLocation())
                .appDomainDescription(entity.getAppDomainDescription())
                .storeCount(storeRepository.countByAppDomainId(entity.getId()))
                .userCount(userRepository.countByDomainId(entity.getId()))
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
