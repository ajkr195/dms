package com.navatech.dms.entity;

import com.navatech.dms.enums.AppDocumentStoreRoleName;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(
    name = "app_document_store_role",
    uniqueConstraints = @UniqueConstraint(columnNames = {"app_document_store_id", "store_role_name"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentStoreRole {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "store_role_name", nullable = false, length = 30)
    private AppDocumentStoreRoleName roleName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_document_store_id", nullable = false)
    private AppDocumentStore appDocumentStore;

    @ManyToMany(mappedBy = "documentStoreRoles", fetch = FetchType.LAZY)
    @Builder.Default
    private Set<AppUser> users = new HashSet<>();
}
