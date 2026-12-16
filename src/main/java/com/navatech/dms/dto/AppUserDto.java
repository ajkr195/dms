package com.navatech.dms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUserDto {
    private Long id;

    @NotBlank(message = "Email ID is required")
    @Email(message = "Please provide a valid email address")
    private String appUserUniqueEmailId;

    private String password;

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String appUserFirstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String appUserLastName;

    @Size(max = 300)
    private String appUserAddress;

    private boolean enabled;
    private Long appDomainId;
    private String appDomainUniqueName;

    @Builder.Default
    private List<String> roles = new ArrayList<>();

    @Builder.Default
    private List<Long> storeRoleIds = new ArrayList<>();

    @Builder.Default
    private List<String> storeRoleLabels = new ArrayList<>();

    private LocalDateTime createdAt;
}
