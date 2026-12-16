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
public class DocumentVersionDto {
    private Long id;
    private Integer versionNumber;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private String changeSummary;
    private String createdByEmail;
    private LocalDateTime createdAt;

    @Builder.Default
    private List<DocumentPropertyValueDto> propertyValues = new ArrayList<>();
}
