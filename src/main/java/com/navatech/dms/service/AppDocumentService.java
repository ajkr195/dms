package com.navatech.dms.service;

import com.navatech.dms.dto.AppDocumentDto;
import com.navatech.dms.dto.DocumentPropertyValueDto;
import com.navatech.dms.dto.DocumentVersionDto;
import com.navatech.dms.entity.*;
import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import com.navatech.dms.exception.BusinessValidationException;
import com.navatech.dms.exception.ResourceNotFoundException;
import com.navatech.dms.repository.*;
import com.navatech.dms.security.AppUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AppDocumentService {

    private final AppDocumentRepository documentRepository;
    private final AppDocumentVersionRepository versionRepository;
    private final AppDocumentTypeRepository typeRepository;
    private final AppDocumentTypePropertyRepository propertyRepository;
    private final AppUserRepository userRepository;
    private final EmailNotificationService emailNotificationService;

    @Transactional(readOnly = true)
    public Page<AppDocumentDto> searchDocuments(Long domainId,
                                                Long storeId,
                                                Long typeId,
                                                String search,
                                                AppUserDetails currentUser,
                                                Pageable pageable) {
        List<Long> accessibleStoreIds = null;
        Long effectiveDomainId = domainId;

        if (!currentUser.isSuperUser()) {
            effectiveDomainId = currentUser.getDomainId();
            accessibleStoreIds = currentUser.getAccessibleStoreIds();
            if (accessibleStoreIds.isEmpty()) {
                return Page.empty(pageable);
            }
        }

        return documentRepository.searchDocuments(effectiveDomainId, storeId, typeId, accessibleStoreIds, search, pageable)
                .map(doc -> toSummaryDto(doc, currentUser));
    }

    @Transactional(readOnly = true)
    public AppDocumentDto getDocumentDetails(Long documentId, AppUserDetails currentUser) {
        AppDocument doc = documentRepository.findWithDetailsById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));

        Long storeId = doc.getAppDocumentType().getAppDocumentStore().getId();
        if (!currentUser.canViewInStore(storeId) && !currentUser.canEditInStore(storeId) && !currentUser.canDeleteInStore(storeId)) {
            throw new AccessDeniedException("You do not have permission to view this document.");
        }

        AppDocumentDto dto = toSummaryDto(doc, currentUser);
        List<AppDocumentVersion> versions = versionRepository.findWithPropertiesByAppDocumentIdOrderByVersionNumberDesc(documentId);

        List<DocumentVersionDto> versionDtos = versions.stream()
                .map(this::toVersionDto)
                .toList();
        dto.setVersions(versionDtos);

        if (!versionDtos.isEmpty()) {
            DocumentVersionDto latest = versionDtos.get(0);
            dto.setCurrentFileName(latest.getFileName());
            dto.setCurrentContentType(latest.getContentType());
            dto.setCurrentFileSize(latest.getFileSize());
        }
        return dto;
    }

    @Transactional
    public AppDocumentDto uploadNewDocument(Long documentTypeId,
                                            String title,
                                            String description,
                                            Map<Long, String> propertyInputs,
                                            MultipartFile file,
                                            AppUserDetails currentUser) {
        List<String> errors = new ArrayList<>();
        if (documentTypeId == null) {
            errors.add("Please select a Document Type.");
        }
        if (title == null || title.isBlank()) {
            errors.add("Document title is required.");
        }
        if (file == null || file.isEmpty()) {
            errors.add("Please attach a document file.");
        }
        if (!errors.isEmpty()) {
            throw new BusinessValidationException(errors);
        }

        AppDocumentType docType = typeRepository.findWithStoreAndDomainById(documentTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Document type not found"));

        Long storeId = docType.getAppDocumentStore().getId();
        if (!currentUser.canCreateInStore(storeId)) {
            throw new AccessDeniedException("You lack DOC_CREATE permission for store: "
                    + docType.getAppDocumentStore().getAppDocumentStoreUniqueName());
        }

        List<AppDocumentTypeProperty> typeProperties = propertyRepository.findByAppDocumentTypeIdOrderByIdAsc(documentTypeId);
        validateProperties(typeProperties, propertyInputs, errors);
        if (!errors.isEmpty()) {
            throw new BusinessValidationException(errors);
        }

        AppUser uploader = userRepository.findById(currentUser.getId()).orElse(null);

        AppDocument doc = AppDocument.builder()
                .documentCode("DOC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .title(title.trim())
                .description(description)
                .currentVersionNumber(1)
                .appDocumentType(docType)
                .uploadedBy(uploader)
                .build();

        AppDocumentVersion v1 = buildVersionEntity(doc, 1, file, propertyInputs, typeProperties,
                "Initial document upload (v1)", currentUser.getEmail());
        doc.getVersions().add(v1);

        AppDocument saved = documentRepository.save(doc);

        emailNotificationService.sendEmail(
                currentUser.getEmail(),
                "NavaTech DMS - Document Uploaded [" + saved.getDocumentCode() + "]",
                "Document '" + saved.getTitle() + "' was uploaded as Version 1."
        );

        return toSummaryDto(saved, currentUser);
    }

    @Transactional
    public AppDocumentDto editDocumentCreateNewVersion(Long documentId,
                                                       Long newDocumentTypeId,
                                                       String title,
                                                       String description,
                                                       String changeSummary,
                                                       Map<Long, String> propertyInputs,
                                                       MultipartFile newFile,
                                                       AppUserDetails currentUser) {
        AppDocument doc = documentRepository.findWithDetailsById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));

        Long storeId = doc.getAppDocumentType().getAppDocumentStore().getId();
        if (!currentUser.canEditInStore(storeId)) {
            throw new AccessDeniedException("You lack DOC_EDIT or DOC_CREATE permission for this store.");
        }

        List<String> errors = new ArrayList<>();
        if (title == null || title.isBlank()) {
            errors.add("Document title is required.");
        }

        AppDocumentType targetType = doc.getAppDocumentType();
        if (newDocumentTypeId != null && !newDocumentTypeId.equals(targetType.getId())) {
            targetType = typeRepository.findWithStoreAndDomainById(newDocumentTypeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Target Document Type not found"));
            if (!currentUser.canEditInStore(targetType.getAppDocumentStore().getId())) {
                throw new AccessDeniedException("You lack edit permissions in the target store.");
            }
        }

        List<AppDocumentTypeProperty> typeProperties = propertyRepository.findByAppDocumentTypeIdOrderByIdAsc(targetType.getId());
        validateProperties(typeProperties, propertyInputs, errors);
        if (!errors.isEmpty()) {
            throw new BusinessValidationException(errors);
        }

        List<AppDocumentVersion> existingVersions = versionRepository.findWithPropertiesByAppDocumentIdOrderByVersionNumberDesc(documentId);
        if (existingVersions.isEmpty()) {
            throw new BusinessValidationException("No existing document version found to base new version on.");
        }
        AppDocumentVersion previousLatest = existingVersions.get(0);

        int nextVersionNum = doc.getCurrentVersionNumber() + 1;
        doc.setTitle(title.trim());
        doc.setDescription(description);
        doc.setAppDocumentType(targetType);
        doc.setCurrentVersionNumber(nextVersionNum);

        AppDocumentVersion nextVersion;
        String summary = (changeSummary != null && !changeSummary.isBlank())
                ? changeSummary.trim()
                : "Updated metadata/properties/file (v" + nextVersionNum + ")";

        if (newFile != null && !newFile.isEmpty()) {
            nextVersion = buildVersionEntity(doc, nextVersionNum, newFile, propertyInputs, typeProperties,
                    summary, currentUser.getEmail());
        } else {
            nextVersion = AppDocumentVersion.builder()
                    .appDocument(doc)
                    .versionNumber(nextVersionNum)
                    .fileName(previousLatest.getFileName())
                    .contentType(previousLatest.getContentType())
                    .fileSize(previousLatest.getFileSize())
                    .fileContent(Arrays.copyOf(previousLatest.getFileContent(), previousLatest.getFileContent().length))
                    .changeSummary(summary)
                    .createdByEmail(currentUser.getEmail())
                    .build();
            attachPropertyValues(nextVersion, typeProperties, propertyInputs);
        }

        doc.getVersions().add(nextVersion);
        AppDocument saved = documentRepository.save(doc);

        emailNotificationService.sendEmail(
                currentUser.getEmail(),
                "NavaTech DMS - New Version Created [" + saved.getDocumentCode() + " v" + nextVersionNum + "]",
                "Document '" + saved.getTitle() + "' has been updated to Version " + nextVersionNum + "."
        );

        return toSummaryDto(saved, currentUser);
    }

    @Transactional(readOnly = true)
    public AppDocumentVersion getVersionForDownload(Long versionId, AppUserDetails currentUser) {
        AppDocumentVersion version = versionRepository.findWithDocumentById(versionId)
                .orElseThrow(() -> new ResourceNotFoundException("Document version not found with ID: " + versionId));

        Long storeId = version.getAppDocument().getAppDocumentType().getAppDocumentStore().getId();
        if (!currentUser.canViewInStore(storeId)) {
            throw new AccessDeniedException("You lack DOC_VIEW permission to download this document version.");
        }
        return version;
    }

    @Transactional
    public void deleteDocument(Long documentId, AppUserDetails currentUser) {
        AppDocument doc = documentRepository.findWithDetailsById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with ID: " + documentId));

        Long storeId = doc.getAppDocumentType().getAppDocumentStore().getId();
        if (!currentUser.canDeleteInStore(storeId)) {
            throw new AccessDeniedException("You lack DOC_DELETE permission for this store.");
        }
        documentRepository.delete(doc);
    }

    private void validateProperties(List<AppDocumentTypeProperty> properties,
                                    Map<Long, String> inputs,
                                    List<String> errors) {
        for (AppDocumentTypeProperty prop : properties) {
            String rawVal = inputs != null ? inputs.get(prop.getId()) : null;
            boolean isEmpty = rawVal == null || rawVal.isBlank();

            if (prop.getAppDocumentTypePropertyRequired() == AppDocumentTypePropertyRequired.YES && isEmpty) {
                errors.add("Property '" + prop.getAppDocumentTypePropertyUniqueName() + "' is required.");
                continue;
            }
            if (!isEmpty && prop.getAppDocumentTypePropertyType() == AppDocumentTypePropertyType.NUMBER) {
                try {
                    Double.parseDouble(rawVal.trim());
                } catch (NumberFormatException ex) {
                    errors.add("Property '" + prop.getAppDocumentTypePropertyUniqueName() + "' must be a valid number.");
                }
            }
        }
    }

    private AppDocumentVersion buildVersionEntity(AppDocument doc,
                                                  int versionNumber,
                                                  MultipartFile file,
                                                  Map<Long, String> inputs,
                                                  List<AppDocumentTypeProperty> properties,
                                                  String changeSummary,
                                                  String creatorEmail) {
        try {
            AppDocumentVersion version = AppDocumentVersion.builder()
                    .appDocument(doc)
                    .versionNumber(versionNumber)
                    .fileName(file.getOriginalFilename() != null ? file.getOriginalFilename() : "document.bin")
                    .contentType(file.getContentType() != null ? file.getContentType() : "application/octet-stream")
                    .fileSize(file.getSize())
                    .fileContent(file.getBytes())
                    .changeSummary(changeSummary)
                    .createdByEmail(creatorEmail)
                    .build();
            attachPropertyValues(version, properties, inputs);
            return version;
        } catch (IOException e) {
            throw new BusinessValidationException("Unable to read uploaded file bytes: " + e.getMessage());
        }
    }

    private void attachPropertyValues(AppDocumentVersion version,
                                      List<AppDocumentTypeProperty> properties,
                                      Map<Long, String> inputs) {
        for (AppDocumentTypeProperty prop : properties) {
            String val = inputs != null ? inputs.getOrDefault(prop.getId(), "") : "";
            version.getPropertyValues().add(AppDocumentPropertyValue.builder()
                    .documentVersion(version)
                    .typeProperty(prop)
                    .propertyValue(val != null ? val.trim() : "")
                    .build());
        }
    }

    private AppDocumentDto toSummaryDto(AppDocument doc, AppUserDetails currentUser) {
        AppDocumentType type = doc.getAppDocumentType();
        AppDocumentStore store = type.getAppDocumentStore();
        AppDomain domain = store.getAppDomain();
        Long storeId = store.getId();

        return AppDocumentDto.builder()
                .id(doc.getId())
                .documentCode(doc.getDocumentCode())
                .title(doc.getTitle())
                .description(doc.getDescription())
                .currentVersionNumber(doc.getCurrentVersionNumber())
                .appDocumentTypeId(type.getId())
                .appDocumentTypeUniquename(type.getAppDocumentTypeUniquename())
                .appDocumentStoreId(storeId)
                .appDocumentStoreUniqueName(store.getAppDocumentStoreUniqueName())
                .appDomainId(domain.getId())
                .appDomainUniqueName(domain.getAppDomainUniqueName())
                .uploadedByEmail(doc.getUploadedBy() != null ? doc.getUploadedBy().getAppUserUniqueEmailId() : "system@navatech.com")
                .createdAt(doc.getCreatedAt())
                .updatedAt(doc.getUpdatedAt())
                .canEdit(currentUser.canEditInStore(storeId))
                .canView(currentUser.canViewInStore(storeId))
                .canDelete(currentUser.canDeleteInStore(storeId))
                .build();
    }

    private DocumentVersionDto toVersionDto(AppDocumentVersion v) {
        List<DocumentPropertyValueDto> propDtos = v.getPropertyValues().stream()
                .map(pv -> DocumentPropertyValueDto.builder()
                        .propertyId(pv.getTypeProperty().getId())
                        .propertyUniqueName(pv.getTypeProperty().getAppDocumentTypePropertyUniqueName())
                        .propertyDescription(pv.getTypeProperty().getAppDocumentTypePropertyDescription())
                        .propertyType(pv.getTypeProperty().getAppDocumentTypePropertyType())
                        .propertyRequired(pv.getTypeProperty().getAppDocumentTypePropertyRequired())
                        .value(pv.getPropertyValue())
                        .build())
                .toList();

        return DocumentVersionDto.builder()
                .id(v.getId())
                .versionNumber(v.getVersionNumber())
                .fileName(v.getFileName())
                .contentType(v.getContentType())
                .fileSize(v.getFileSize())
                .changeSummary(v.getChangeSummary())
                .createdByEmail(v.getCreatedByEmail())
                .createdAt(v.getCreatedAt())
                .propertyValues(propDtos)
                .build();
    }
}
