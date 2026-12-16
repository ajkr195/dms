package com.navatech.dms.service;

import com.navatech.dms.dto.DashboardStatsDto;
import com.navatech.dms.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardAnalyticsService {

    private final AppDomainRepository domainRepository;
    private final AppDocumentStoreRepository storeRepository;
    private final AppDocumentTypeRepository typeRepository;
    private final AppDocumentTypePropertyRepository propertyRepository;
    private final AppUserRepository userRepository;
    private final AppDocumentRepository documentRepository;
    private final AppDocumentVersionRepository versionRepository;

    @Transactional(readOnly = true)
    public DashboardStatsDto getStats(Long domainId) {
        long totalDomains = domainRepository.count();
        long totalStores = domainId == null ? storeRepository.count() : storeRepository.countByAppDomainId(domainId);
        long totalTypes = typeRepository.countByDomainId(domainId);
        long totalProperties = propertyRepository.countByDomainId(domainId);
        long totalUsers = userRepository.countByDomainId(domainId);
        long activeUsers = userRepository.countEnabledByDomainId(domainId);
        long totalDocuments = documentRepository.countByDomainId(domainId);
        long totalVersions = versionRepository.countByDomainId(domainId);

        int activeUserPct = totalUsers == 0 ? 0 : (int) Math.min(100, Math.round((activeUsers * 100.0) / totalUsers));
        int storeUtilPct = totalDomains == 0 ? 0 : (int) Math.min(100, Math.round((totalStores * 100.0) / (domainId == null ? totalDomains * 10.0 : 10.0)));
        int docCoveragePct = totalTypes == 0 ? 0 : (int) Math.min(100, Math.max(12, Math.round((totalDocuments * 100.0) / Math.max(10, totalTypes / 10.0))));
        int versionGrowthPct = totalDocuments == 0 ? 0 : (int) Math.min(100, Math.round((totalVersions * 50.0) / totalDocuments));

        List<String> storeLabels = new ArrayList<>();
        List<Long> storeCounts = new ArrayList<>();
        List<Object[]> rows = documentRepository.countDocumentsPerStore(domainId);
        for (Object[] row : rows) {
            storeLabels.add((String) row[0]);
            storeCounts.add((Long) row[1]);
        }

        if (storeLabels.isEmpty()) {
            storeRepository.searchStores(domainId, null, org.springframework.data.domain.PageRequest.of(0, 6))
                    .forEach(s -> {
                        storeLabels.add(s.getAppDocumentStoreUniqueName());
                        storeCounts.add(0L);
                    });
        }

        return DashboardStatsDto.builder()
                .totalDomains(totalDomains)
                .totalStores(totalStores)
                .totalTypes(totalTypes)
                .totalProperties(totalProperties)
                .totalUsers(totalUsers)
                .activeUsers(activeUsers)
                .totalDocuments(totalDocuments)
                .totalVersions(totalVersions)
                .activeUserPercent(activeUserPct)
                .storeUtilizationPercent(storeUtilPct)
                .documentCoveragePercent(docCoveragePct)
                .versionGrowthPercent(versionGrowthPct)
                .storeChartLabels(storeLabels)
                .storeChartCounts(storeCounts)
                .build();
    }
}
