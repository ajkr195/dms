package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.DashboardStatsDto;
import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardRestController {

    private final DashboardAnalyticsService analyticsService;

    @GetMapping("/stats")
    public DashboardStatsDto getStats(@RequestParam(required = false) Long domainId,
                                      @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();
        return analyticsService.getStats(effectiveDomainId);
    }
}
