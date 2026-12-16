package com.navatech.dms.dto;

import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DashboardStatsDto {
    private long totalDomains;
    private long totalStores;
    private long totalTypes;
    private long totalProperties;
    private long totalUsers;
    private long activeUsers;
    private long totalDocuments;
    private long totalVersions;

    private int activeUserPercent;
    private int storeUtilizationPercent;
    private int documentCoveragePercent;
    private int versionGrowthPercent;

    @Builder.Default
    private List<String> storeChartLabels = new ArrayList<>();

    @Builder.Default
    private List<Long> storeChartCounts = new ArrayList<>();
}
