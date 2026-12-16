package com.navatech.dms.controller.web;

import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDomainService;
import com.navatech.dms.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class DashboardWebController {

    private final AppDomainService domainService;
    private final DashboardAnalyticsService analyticsService;

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) Long domainId,
                            @AuthenticationPrincipal AppUserDetails currentUser,
                            Model model) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("domains", domainService.findAllDomains());
        model.addAttribute("selectedDomainId", effectiveDomainId);
        model.addAttribute("stats", analyticsService.getStats(effectiveDomainId));
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }
}
