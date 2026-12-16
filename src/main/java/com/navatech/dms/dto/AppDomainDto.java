package com.navatech.dms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDomainDto {
    private Long id;

    @NotBlank(message = "Domain unique name is required")
    @Size(max = 120, message = "Domain name must not exceed 120 characters")
    private String appDomainUniqueName;

    @NotBlank(message = "Domain location is required")
    @Size(max = 150, message = "Domain location must not exceed 150 characters")
    private String appDomainLocation;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String appDomainDescription;

    private long storeCount;
    private long userCount;
    private LocalDateTime createdAt;
}
