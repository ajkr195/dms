package com.navatech.dms.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "app_document_store")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentStore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_document_store_unique_name", nullable = false, unique = true, length = 150)
    private String appDocumentStoreUniqueName;

    @Column(name = "app_document_store_description", length = 500)
    private String appDocumentStoreDescription;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_domain_id", nullable = false)
    private AppDomain appDomain;

    @OneToMany(mappedBy = "appDocumentStore", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AppDocumentType> documentTypes = new ArrayList<>();

    @OneToMany(mappedBy = "appDocumentStore", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<AppDocumentStoreRole> storeRoles = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }
}
