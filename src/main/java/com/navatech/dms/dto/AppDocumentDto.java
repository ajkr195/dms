package com.navatech.dms.dto;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentDto {
    private Long id;
    private String documentCode;
    private String title;
    private String description;
    private Integer currentVersionNumber;
    private Long appDocumentTypeId;
    private String appDocumentTypeUniquename;
    private Long appDocumentStoreId;
    private String appDocumentStoreUniqueName;
    private Long appDomainId;
    private String appDomainUniqueName;
    private String uploadedByEmail;
    private String currentFileName;
    private String currentContentType;
    private Long currentFileSize;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    private boolean canEdit;
    private boolean canView;
    private boolean canDelete;

    @Builder.Default
    private List<DocumentVersionDto> versions = new ArrayList<>();
}
