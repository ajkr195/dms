package com.navatech.dms.service;

import com.navatech.dms.dto.AppDocumentTypePropertyDto;
import com.navatech.dms.entity.AppDocumentType;
import com.navatech.dms.entity.AppDocumentTypeProperty;
import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.exception.ResourceNotFoundException;
import com.navatech.dms.repository.AppDocumentTypePropertyRepository;
import com.navatech.dms.repository.AppDocumentTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AppDocumentTypePropertyService {

    private final AppDocumentTypePropertyRepository propertyRepository;
    private final AppDocumentTypeRepository typeRepository;

    @Transactional(readOnly = true)
    public Page<AppDocumentTypePropertyDto> searchProperties(Long domainId,
                                                             Long typeId,
                                                             AppDocumentTypePropertyType propType,
                                                             AppDocumentTypePropertyRequired required,
                                                             String search,
                                                             Pageable pageable) {
        return propertyRepository.searchProperties(domainId, typeId, propType, required, search, pageable)
                .map(this::toDto);
    }

    @Transactional(readOnly = true)
    public List<AppDocumentTypePropertyDto> findByTypeId(Long typeId) {
        return propertyRepository.findByAppDocumentTypeIdOrderByIdAsc(typeId).stream()
                .map(p -> AppDocumentTypePropertyDto.builder()
                        .id(p.getId())
                        .appDocumentTypePropertyUniqueName(p.getAppDocumentTypePropertyUniqueName())
                        .appDocumentTypePropertyDescription(p.getAppDocumentTypePropertyDescription())
                        .appDocumentTypePropertyType(p.getAppDocumentTypePropertyType())
                        .appDocumentTypePropertyRequired(p.getAppDocumentTypePropertyRequired())
                        .appDocumentTypeId(typeId)
                        .build())
                .toList();
    }

    @Transactional(readOnly = true)
    public AppDocumentTypePropertyDto getById(Long id) {
        AppDocumentTypeProperty prop = propertyRepository.findWithHierarchyById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + id));
        return toDto(prop);
    }

    @Transactional
    public AppDocumentTypePropertyDto create(AppDocumentTypePropertyDto dto) {
        String name = dto.getAppDocumentTypePropertyUniqueName().trim();
        if (propertyRepository.existsByAppDocumentTypePropertyUniqueName(name)) {
            throw new BusinessValidationException("Property unique name already exists: " + name);
        }
        AppDocumentType type = typeRepository.findWithStoreAndDomainById(dto.getAppDocumentTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found with ID: " + dto.getAppDocumentTypeId()));

        AppDocumentTypeProperty prop = AppDocumentTypeProperty.builder()
                .appDocumentTypePropertyUniqueName(name)
                .appDocumentTypePropertyDescription(dto.getAppDocumentTypePropertyDescription())
                .appDocumentTypePropertyType(dto.getAppDocumentTypePropertyType())
                .appDocumentTypePropertyRequired(dto.getAppDocumentTypePropertyRequired())
                .appDocumentType(type)
                .build();
        return toDto(propertyRepository.save(prop));
    }

    @Transactional
    public AppDocumentTypePropertyDto update(Long id, AppDocumentTypePropertyDto dto) {
        AppDocumentTypeProperty prop = propertyRepository.findWithHierarchyById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with ID: " + id));

        String name = dto.getAppDocumentTypePropertyUniqueName().trim();
        if (!prop.getAppDocumentTypePropertyUniqueName().equalsIgnoreCase(name)
                && propertyRepository.existsByAppDocumentTypePropertyUniqueName(name)) {
            throw new BusinessValidationException("Property unique name already exists: " + name);
        }

        AppDocumentType type = typeRepository.findWithStoreAndDomainById(dto.getAppDocumentTypeId())
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found with ID: " + dto.getAppDocumentTypeId()));

        prop.setAppDocumentTypePropertyUniqueName(name);
        prop.setAppDocumentTypePropertyDescription(dto.getAppDocumentTypePropertyDescription());
        prop.setAppDocumentTypePropertyType(dto.getAppDocumentTypePropertyType());
        prop.setAppDocumentTypePropertyRequired(dto.getAppDocumentTypePropertyRequired());
        prop.setAppDocumentType(type);

        return toDto(propertyRepository.save(prop));
    }

    @Transactional
    public void delete(Long id) {
        if (!propertyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Property not found with ID: " + id);
        }
        propertyRepository.deleteById(id);
    }

    private AppDocumentTypePropertyDto toDto(AppDocumentTypeProperty entity) {
        return AppDocumentTypePropertyDto.builder()
                .id(entity.getId())
                .appDocumentTypePropertyUniqueName(entity.getAppDocumentTypePropertyUniqueName())
                .appDocumentTypePropertyDescription(entity.getAppDocumentTypePropertyDescription())
                .appDocumentTypePropertyType(entity.getAppDocumentTypePropertyType())
                .appDocumentTypePropertyRequired(entity.getAppDocumentTypePropertyRequired())
                .appDocumentTypeId(entity.getAppDocumentType().getId())
                .appDocumentTypeUniquename(entity.getAppDocumentType().getAppDocumentTypeUniquename())
                .appDocumentStoreUniqueName(entity.getAppDocumentType().getAppDocumentStore().getAppDocumentStoreUniqueName())
                .appDomainUniqueName(entity.getAppDocumentType().getAppDocumentStore().getAppDomain().getAppDomainUniqueName())
                .build();
    }
}
