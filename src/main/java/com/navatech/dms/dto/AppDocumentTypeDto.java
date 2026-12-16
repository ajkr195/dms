package com.navatech.dms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentTypeDto {
    private Long id;

    @NotBlank(message = "Document type unique name is required")
    @Size(max = 180, message = "Type name must not exceed 180 characters")
    private String appDocumentTypeUniquename;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String appDocumentTypeDescription;

    @NotNull(message = "Parent document store is required")
    private Long appDocumentStoreId;

    private String appDocumentStoreUniqueName;
    private Long appDomainId;
    private String appDomainUniqueName;
    private long propertyCount;
    private long documentCount;
    private LocalDateTime createdAt;
}
