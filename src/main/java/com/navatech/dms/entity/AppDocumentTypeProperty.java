package com.navatech.dms.entity;

import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "app_document_type_property")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppDocumentTypeProperty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_document_type_property_unique_name", nullable = false, unique = true, length = 200)
    private String appDocumentTypePropertyUniqueName;

    @Column(name = "app_document_type_property_description", length = 500)
    private String appDocumentTypePropertyDescription;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false, length = 20)
    private AppDocumentTypePropertyType appDocumentTypePropertyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "property_required", nullable = false, length = 10)
    private AppDocumentTypePropertyRequired appDocumentTypePropertyRequired;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "app_document_type_id", nullable = false)
    private AppDocumentType appDocumentType;
}
