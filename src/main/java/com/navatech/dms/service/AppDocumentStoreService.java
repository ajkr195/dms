package com.navatech.dms.service;

import com.navatech.dms.dto.AppDocumentStoreDto;
import com.navatech.dms.entity.AppDocumentStore;
import com.navatech.dms.entity.AppDocumentStoreRole;
import com.navatech.dms.entity.AppDomain;
import com.navatech.dms.enums.AppDocumentStoreRoleName;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.exception.ResourceNotFoundException;
import com.navatech.dms.repository.AppDocumentStoreRepository;
import com.navatech.dms.repository.AppDomainRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppDocumentStoreService {

    private final AppDocumentStoreRepository storeRepository;
    private final AppDomainRepository domainRepository;

    @Transactional(readOnly = true)
    public Page<AppDocumentStoreDto> searchStores(Long domainId, String search, Pageable pageable) {
        return storeRepository.searchStores(domainId, search, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<AppDocumentStoreDto> findByDomainId(Long domainId) {
        if (domainId == null) {
            return storeRepository.findAll().stream().map(this::toDto).toList();
        }
        return storeRepository.findByAppDomainId(domainId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AppDocumentStoreDto getById(Long id) {
        AppDocumentStore store = storeRepository.findWithDomainById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document store not found with ID: " + id));
        return toDto(store);
    }

    @Transactional
    public AppDocumentStoreDto create(AppDocumentStoreDto dto) {
        String name = dto.getAppDocumentStoreUniqueName().trim();
        if (storeRepository.existsByAppDocumentStoreUniqueName(name)) {
            throw new BusinessValidationException("Document store unique name already exists: " + name);
        }
        AppDomain domain = domainRepository.findById(dto.getAppDomainId())
                .orElseThrow(() -> new ResourceNotFoundException("Domain not found with ID: " + dto.getAppDomainId()));

        AppDocumentStore store = AppDocumentStore.builder()
                .appDocumentStoreUniqueName(name)
                .appDocumentStoreDescription(dto.getAppDocumentStoreDescription())
                .appDomain(domain)
                .build();

        for (AppDocumentStoreRoleName roleName : AppDocumentStoreRoleName.values()) {
            store.getStoreRoles().add(AppDocumentStoreRole.builder()
                    .roleName(roleName)
                    .appDocumentStore(store)
                    .build());
        }

        return toDto(storeRepository.save(store));
    }

    @Transactional
    public AppDocumentStoreDto update(Long id, AppDocumentStoreDto dto) {
        AppDocumentStore store = storeRepository.findWithDomainById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document store not found with ID: " + id));

        String name = dto.getAppDocumentStoreUniqueName().trim();
        if (!store.getAppDocumentStoreUniqueName().equalsIgnoreCase(name)
                && storeRepository.existsByAppDocumentStoreUniqueName(name)) {
            throw new BusinessValidationException("Document store unique name already exists: " + name);
        }

        AppDomain domain = domainRepository.findById(dto.getAppDomainId())
                .orElseThrow(() -> new ResourceNotFoundException("Domain not found with ID: " + dto.getAppDomainId()));

        store.setAppDocumentStoreUniqueName(name);
        store.setAppDocumentStoreDescription(dto.getAppDocumentStoreDescription());
        store.setAppDomain(domain);

        return toDto(storeRepository.save(store));
    }

    @Transactional
    public void delete(Long id) {
        if (!storeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Document store not found with ID: " + id);
        }
        storeRepository.deleteById(id);
    }

    private AppDocumentStoreDto toDto(AppDocumentStore entity) {
        return AppDocumentStoreDto.builder()
                .id(entity.getId())
                .appDocumentStoreUniqueName(entity.getAppDocumentStoreUniqueName())
                .appDocumentStoreDescription(entity.getAppDocumentStoreDescription())
                .appDomainId(entity.getAppDomain().getId())
                .appDomainUniqueName(entity.getAppDomain().getAppDomainUniqueName())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
