package com.navatech.dms.config;

import com.navatech.dms.entity.*;
import com.navatech.dms.enums.AppDocumentStoreRoleName;
import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import com.navatech.dms.enums.AppRoleName;
import com.navatech.dms.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final AppDomainRepository domainRepository;
    private final AppRoleRepository roleRepository;
    private final AppUserRepository userRepository;
    private final AppDocumentStoreRoleRepository storeRoleRepository;
    private final AppDocumentTypeRepository typeRepository;
    private final AppDocumentTypePropertyRepository propertyRepository;
    private final AppDocumentRepository documentRepository;
    private final PasswordEncoder passwordEncoder;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public void run(String... args) {
        if (domainRepository.count() > 0) {
            return;
        }

        log.info("Initializing NavaTech DMS hierarchy: 10 Domains x 10 Stores x 100 Types x 5 Required TEXT Properties...");
        long start = System.currentTimeMillis();

        AppRole superUserRole = roleRepository.save(AppRole.builder()
                .roleName(AppRoleName.SUPERUSER)
                .description("Full system and domain administrator")
                .build());
        AppRole auditorRole = roleRepository.save(AppRole.builder()
                .roleName(AppRoleName.AUDITOR)
                .description("Enterprise compliance auditor")
                .build());
        AppRole guestRole = roleRepository.save(AppRole.builder()
                .roleName(AppRoleName.GUEST)
                .description("Standard registered workspace user")
                .build());

        String[] locations = {
            "New York, USA", "London, UK", "Frankfurt, Germany", "Tokyo, Japan", "Singapore",
            "Toronto, Canada", "Sydney, Australia", "Zurich, Switzerland", "Amsterdam, Netherlands", "San Ramon, USA"
        };

        Long firstDomainId = null;
        Long firstStoreId = null;

        for (int d = 1; d <= 10; d++) {
            String domainCode = String.format("DOM-%02d", d);
            AppDomain domain = AppDomain.builder()
                    .appDomainUniqueName(domainCode + "-Enterprise")
                    .appDomainLocation(locations[d - 1])
                    .appDomainDescription("Enterprise Operations Domain #" + d + " (" + locations[d - 1] + ")")
                    .createdAt(LocalDateTime.now())
                    .build();
            entityManager.persist(domain);
            if (firstDomainId == null) firstDomainId = domain.getId();

            for (int s = 1; s <= 10; s++) {
                String storeName = String.format("%s-STR-%02d", domainCode, s);
                AppDocumentStore store = AppDocumentStore.builder()
                        .appDocumentStoreUniqueName(storeName)
                        .appDocumentStoreDescription("Repository Store " + s + " for " + domain.getAppDomainUniqueName())
                        .appDomain(domain)
                        .createdAt(LocalDateTime.now())
                        .build();
                entityManager.persist(store);
                if (firstStoreId == null) firstStoreId = store.getId();

                for (AppDocumentStoreRoleName srName : AppDocumentStoreRoleName.values()) {
                    AppDocumentStoreRole storeRole = AppDocumentStoreRole.builder()
                            .roleName(srName)
                            .appDocumentStore(store)
                            .build();
                    entityManager.persist(storeRole);
                }

                for (int t = 1; t <= 100; t++) {
                    String typeName = String.format("%s-TYP-%03d", storeName, t);
                    AppDocumentType docType = AppDocumentType.builder()
                            .appDocumentTypeUniquename(typeName)
                            .appDocumentTypeDescription("Workflow Case Document Schema #" + t + " in " + storeName)
                            .appDocumentStore(store)
                            .createdAt(LocalDateTime.now())
                            .build();
                    entityManager.persist(docType);

                    for (int p = 1; p <= 5; p++) {
                        AppDocumentTypeProperty prop = AppDocumentTypeProperty.builder()
                                .appDocumentTypePropertyUniqueName(String.format("%s-PROP-%d", typeName, p))
                                .appDocumentTypePropertyDescription("Mandatory Metadata Field #" + p + " for " + typeName)
                                .appDocumentTypePropertyType(AppDocumentTypePropertyType.TEXT)
                                .appDocumentTypePropertyRequired(AppDocumentTypePropertyRequired.YES)
                                .appDocumentType(docType)
                                .build();
                        entityManager.persist(prop);
                    }

                    if (t % 25 == 0) {
                        entityManager.flush();
                        entityManager.clear();
                        domain = entityManager.getReference(AppDomain.class, domain.getId());
                        store = entityManager.getReference(AppDocumentStore.class, store.getId());
                    }
                }
            }
        }

        entityManager.flush();
        entityManager.clear();

        List<AppDomain> allDomains = domainRepository.findAll();
        AppDomain reloadedFirstDomain = domainRepository.findById(firstDomainId).orElseThrow();
        final Long targetStoreId = firstStoreId;

        AppUser superUser = AppUser.builder()
                .appUserUniqueEmailId("admin@navatech.com")
                .password(passwordEncoder.encode("admin123"))
                .appUserFirstName("Nava")
                .appUserLastName("SuperAdmin")
                .appUserAddress("100 Enterprise Way, San Ramon, CA")
                .enabled(true)
                .appDomain(reloadedFirstDomain)
                .roles(new HashSet<>(Set.of(superUserRole, auditorRole)))
                .build();
        userRepository.save(superUser);

        // --- 107 non-SuperUser AppUser accounts ---
        List<AppDocumentStoreRole> firstStoreRoles = storeRoleRepository.findAllByDomainId(reloadedFirstDomain.getId())
                .stream()
                .filter(sr -> sr.getAppDocumentStore().getId().equals(targetStoreId))
                .toList();

        // #1 of 107: active operator user
        AppUser operatorUser = AppUser.builder()
                .appUserUniqueEmailId("operator@navatech.com")
                .password(passwordEncoder.encode("user123"))
                .appUserFirstName("Alex")
                .appUserLastName("Mercer")
                .appUserAddress("250 Market St, San Francisco, CA")
                .enabled(true)
                .appDomain(reloadedFirstDomain)
                .roles(new HashSet<>(Set.of(guestRole)))
                .documentStoreRoles(new HashSet<>(firstStoreRoles))
                .build();
        userRepository.save(operatorUser);

        // #2 of 107: pending user awaiting activation
        AppUser pendingUser = AppUser.builder()
                .appUserUniqueEmailId("pending@navatech.com")
                .password(passwordEncoder.encode("user123"))
                .appUserFirstName("Jordan")
                .appUserLastName("Lee")
                .appUserAddress("742 Evergreen Terrace")
                .enabled(false)
                .appDomain(reloadedFirstDomain)
                .roles(new HashSet<>(Set.of(guestRole)))
                .build();
        userRepository.save(pendingUser);

        // #3 through #107 of 107: 105 additional non-SuperUser accounts
        String encodedDefaultPassword = passwordEncoder.encode("user123");
        Map<Long, List<AppDocumentStoreRole>> storeRolesByDomainId = new HashMap<>();
        for (AppDomain dom : allDomains) {
            storeRolesByDomainId.put(dom.getId(), storeRoleRepository.findAllByDomainId(dom.getId()));
        }

        for (int i = 3; i <= 107; i++) {
            AppDomain assignedDomain = allDomains.get((i - 1) % allDomains.size());
            String num = String.format("%03d", i);
            boolean isAuditor = (i % 5 == 0);
            boolean isEnabled = (i % 11 != 0);

            Set<AppRole> assignedRoles = isAuditor
                    ? new HashSet<>(Set.of(auditorRole, guestRole))
                    : new HashSet<>(Set.of(guestRole));

            List<AppDocumentStoreRole> domainStoreRoles = storeRolesByDomainId.getOrDefault(assignedDomain.getId(), List.of());
            Set<AppDocumentStoreRole> assignedStoreRoles = new HashSet<>();
            if (!domainStoreRoles.isEmpty()) {
                int startIdx = (i * 2) % domainStoreRoles.size();
                for (int offset = 0; offset < Math.min(3, domainStoreRoles.size()); offset++) {
                    assignedStoreRoles.add(domainStoreRoles.get((startIdx + offset) % domainStoreRoles.size()));
                }
            }

            AppUser user = AppUser.builder()
                    .appUserUniqueEmailId("user" + num + "@navatech.com")
                    .password(encodedDefaultPassword)
                    .appUserFirstName("Member" + num)
                    .appUserLastName("Navatech" + num)
                    .appUserAddress(i + "00 Enterprise Plaza, Suite " + i)
                    .enabled(isEnabled)
                    .appDomain(assignedDomain)
                    .roles(assignedRoles)
                    .documentStoreRoles(assignedStoreRoles)
                    .build();
            entityManager.persist(user);

            if (i % 25 == 0) {
                entityManager.flush();
                entityManager.clear();
                allDomains = domainRepository.findAll();
                reloadedFirstDomain = domainRepository.findById(firstDomainId).orElseThrow();
                superUser = entityManager.getReference(AppUser.class, superUser.getId());
                encodedDefaultPassword = passwordEncoder.encode("user123");
            }
        }

        entityManager.flush();
        entityManager.clear();

        superUser = userRepository.findById(superUser.getId()).orElseThrow();

        List<AppDocumentType> sampleTypes = typeRepository.findByAppDocumentStoreId(targetStoreId);
        if (!sampleTypes.isEmpty()) {
            AppDocumentType sampleType = sampleTypes.get(0);
            List<AppDocumentTypeProperty> props = propertyRepository.findByAppDocumentTypeIdOrderByIdAsc(sampleType.getId());

            AppDocument doc = AppDocument.builder()
                    .documentCode("DOC-90001")
                    .title("Q4 Enterprise SLA Compliance Charter")
                    .description("Master compliance agreement with full audit trail")
                    .currentVersionNumber(2)
                    .appDocumentType(sampleType)
                    .uploadedBy(superUser)
                    .build();

            AppDocumentVersion v1 = AppDocumentVersion.builder()
                    .appDocument(doc)
                    .versionNumber(1)
                    .fileName("SLA_Charter_v1.txt")
                    .contentType("text/plain")
                    .fileSize(68L)
                    .fileContent("NavaTech Enterprise SLA Charter - Draft Revision 1".getBytes(StandardCharsets.UTF_8))
                    .changeSummary("Initial upload v1")
                    .createdByEmail("admin@navatech.com")
                    .build();
            for (int i = 0; i < props.size(); i++) {
                v1.getPropertyValues().add(AppDocumentPropertyValue.builder()
                        .documentVersion(v1)
                        .typeProperty(props.get(i))
                        .propertyValue("Initial-Value-" + (i + 1))
                        .build());
            }

            AppDocumentVersion v2 = AppDocumentVersion.builder()
                    .appDocument(doc)
                    .versionNumber(2)
                    .fileName("SLA_Charter_v2_Final.txt")
                    .contentType("text/plain")
                    .fileSize(74L)
                    .fileContent("NavaTech Enterprise SLA Charter - Approved Revision 2".getBytes(StandardCharsets.UTF_8))
                    .changeSummary("Updated compliance metadata and final sign-off")
                    .createdByEmail("admin@navatech.com")
                    .build();
            for (int i = 0; i < props.size(); i++) {
                v2.getPropertyValues().add(AppDocumentPropertyValue.builder()
                        .documentVersion(v2)
                        .typeProperty(props.get(i))
                        .propertyValue("Approved-Value-" + (i + 1))
                        .build());
            }

            doc.getVersions().add(v1);
            doc.getVersions().add(v2);
            documentRepository.save(doc);
        }

        log.info("DataInitializer completed in {} ms (10 Domains, 100 Stores, 10,000 Types, 50,000 Properties, 1 SuperUser + 107 Non-SuperUsers).",
                System.currentTimeMillis() - start);
    }
}
