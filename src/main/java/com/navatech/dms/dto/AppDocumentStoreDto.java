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
public class AppDocumentStoreDto {
    private Long id;

    @NotBlank(message = "Document store unique name is required")
    @Size(max = 150, message = "Store name must not exceed 150 characters")
    private String appDocumentStoreUniqueName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String appDocumentStoreDescription;

    @NotNull(message = "Parent domain is required")
    private Long appDomainId;

    private String appDomainUniqueName;
    private long documentTypeCount;
    private LocalDateTime createdAt;
}
