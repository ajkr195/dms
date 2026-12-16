package com.navatech.dms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "app_user")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_user_unique_email_id", nullable = false, unique = true, length = 160)
    private String appUserUniqueEmailId;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Column(name = "app_user_first_name", nullable = false, length = 100)
    private String appUserFirstName;

    @Column(name = "app_user_last_name", nullable = false, length = 100)
    private String appUserLastName;

    @Column(name = "app_user_address", length = 300)
    private String appUserAddress;

    @Column(name = "enabled", nullable = false)
    @Builder.Default
    private boolean enabled = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "app_domain_id")
    private AppDomain appDomain;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "app_user_roles",
        joinColumns = @JoinColumn(name = "app_user_id"),
        inverseJoinColumns = @JoinColumn(name = "app_role_id")
    )
    @Builder.Default
    private Set<AppRole> roles = new HashSet<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "app_user_store_roles",
        joinColumns = @JoinColumn(name = "app_user_id"),
        inverseJoinColumns = @JoinColumn(name = "app_document_store_role_id")
    )
    @Builder.Default
    private Set<AppDocumentStoreRole> documentStoreRoles = new HashSet<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
