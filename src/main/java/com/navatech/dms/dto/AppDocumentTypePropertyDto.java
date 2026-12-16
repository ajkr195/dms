package com.navatech.dms.dto;

import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentTypePropertyDto {
    private Long id;

    @NotBlank(message = "Property unique name is required")
    @Size(max = 200, message = "Property name must not exceed 200 characters")
    private String appDocumentTypePropertyUniqueName;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String appDocumentTypePropertyDescription;

    @NotNull(message = "Property type is required")
    private AppDocumentTypePropertyType appDocumentTypePropertyType;

    @NotNull(message = "Property required flag is required")
    private AppDocumentTypePropertyRequired appDocumentTypePropertyRequired;

    @NotNull(message = "Parent document type is required")
    private Long appDocumentTypeId;

    private String appDocumentTypeUniquename;
    private String appDocumentStoreUniqueName;
    private String appDomainUniqueName;
}
