package com.navatech.dms.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_document_property_value")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentPropertyValue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_document_version_id", nullable = false)
    private AppDocumentVersion documentVersion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_document_type_property_id", nullable = false)
    private AppDocumentTypeProperty typeProperty;

    @Column(name = "property_value", length = 1000)
    private String propertyValue;
}
