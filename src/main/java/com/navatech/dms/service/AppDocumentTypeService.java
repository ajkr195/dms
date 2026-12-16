package com.navatech.dms.service;

import com.navatech.dms.dto.AppDocumentTypeDto;
import com.navatech.dms.entity.AppDocumentStore;
import com.navatech.dms.entity.AppDocumentType;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.exception.ResourceNotFoundException;
import com.navatech.dms.repository.AppDocumentStoreRepository;
import com.navatech.dms.repository.AppDocumentTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppDocumentTypeService {

    private final AppDocumentTypeRepository typeRepository;
    private final AppDocumentStoreRepository storeRepository;

    @Transactional(readOnly = true)
    public Page<AppDocumentTypeDto> searchTypes(Long domainId, Long storeId, String search, Pageable pageable) {
        return typeRepository.searchTypes(domainId, storeId, search, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<AppDocumentTypeDto> findAllByDomainId(Long domainId) {
        return typeRepository.findAllByDomainId(domainId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AppDocumentTypeDto getById(Long id) {
        AppDocumentType type = typeRepository.findWithStoreAndDomainById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found with ID: " + id));
        return toDto(type);
    }

    @Transactional
    public AppDocumentTypeDto create(AppDocumentTypeDto dto) {
        String name = dto.getAppDocumentTypeUniquename().trim();
        if (typeRepository.existsByAppDocumentTypeUniquename(name)) {
            throw new BusinessValidationException("Document type unique name already exists: " + name);
        }
        AppDocumentStore store = storeRepository.findWithDomainById(dto.getAppDocumentStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Document store not found with ID: " + dto.getAppDocumentStoreId()));

        AppDocumentType type = AppDocumentType.builder()
                .appDocumentTypeUniquename(name)
                .appDocumentTypeDescription(dto.getAppDocumentTypeDescription())
                .appDocumentStore(store)
                .build();
        return toDto(typeRepository.save(type));
    }

    @Transactional
    public AppDocumentTypeDto update(Long id, AppDocumentTypeDto dto) {
        AppDocumentType type = typeRepository.findWithStoreAndDomainById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found with ID: " + id));

        String name = dto.getAppDocumentTypeUniquename().trim();
        if (!type.getAppDocumentTypeUniquename().equalsIgnoreCase(name)
                && typeRepository.existsByAppDocumentTypeUniquename(name)) {
            throw new BusinessValidationException("Document type unique name already exists: " + name);
        }

        AppDocumentStore store = storeRepository.findWithDomainById(dto.getAppDocumentStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Document store not found with ID: " + dto.getAppDocumentStoreId()));

        type.setAppDocumentTypeUniquename(name);
        type.setAppDocumentTypeDescription(dto.getAppDocumentTypeDescription());
        type.setAppDocumentStore(store);

        return toDto(typeRepository.save(type));
    }

    @Transactional
    public void delete(Long id) {
        if (!typeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Document type not found with ID: " + id);
        }
        typeRepository.deleteById(id);
    }

    private AppDocumentTypeDto toDto(AppDocumentType entity) {
        return AppDocumentTypeDto.builder()
                .id(entity.getId())
                .appDocumentTypeUniquename(entity.getAppDocumentTypeUniquename())
                .appDocumentTypeDescription(entity.getAppDocumentTypeDescription())
                .appDocumentStoreId(entity.getAppDocumentStore().getId())
                .appDocumentStoreUniqueName(entity.getAppDocumentStore().getAppDocumentStoreUniqueName())
                .appDomainId(entity.getAppDocumentStore().getAppDomain().getId())
                .appDomainUniqueName(entity.getAppDocumentStore().getAppDomain().getAppDomainUniqueName())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
