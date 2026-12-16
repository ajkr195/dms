package com.navatech.dms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "app_domain")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_domain_unique_name", nullable = false, unique = true, length = 120)
    private String appDomainUniqueName;

    @Column(name = "app_domain_location", nullable = false, length = 150)
    private String appDomainLocation;

    @Column(name = "app_domain_description", length = 500)
    private String appDomainDescription;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "appDomain", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AppDocumentStore> documentStores = new ArrayList<>();

    @OneToMany(mappedBy = "appDomain", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @Builder.Default
    private List<AppUser> users = new ArrayList<>();

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
