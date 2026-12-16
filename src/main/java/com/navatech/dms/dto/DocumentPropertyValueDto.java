package com.navatech.dms.dto;

import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentPropertyValueDto {
    private Long propertyId;
    private String propertyUniqueName;
    private String propertyDescription;
    private AppDocumentTypePropertyType propertyType;
    private AppDocumentTypePropertyRequired propertyRequired;
    private String value;
}
