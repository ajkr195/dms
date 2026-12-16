package com.navatech.dms.controller.web;

import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import com.navatech.dms.enums.AppRoleName;
import com.navatech.dms.repository.AppDocumentStoreRoleRepository;
import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDocumentStoreService;
import com.navatech.dms.service.AppDocumentTypeService;
import com.navatech.dms.service.AppDomainService;
import com.navatech.dms.service.DashboardAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('SUPERUSER')")
@RequiredArgsConstructor
public class AdminWebController {

    private final AppDomainService domainService;
    private final AppDocumentStoreService storeService;
    private final AppDocumentTypeService typeService;
    private final AppDocumentStoreRoleRepository storeRoleRepository;
    private final DashboardAnalyticsService analyticsService;

    private void populateCommonAdminAttributes(Long domainId, AppUserDetails currentUser, Model model, String activePage) {
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("domains", domainService.findAllDomains());
        model.addAttribute("selectedDomainId", domainId);
        model.addAttribute("stats", analyticsService.getStats(domainId));
        model.addAttribute("activePage", activePage);
    }

    @GetMapping("/domains")
    public String domainsPage(@RequestParam(required = false) Long domainId,
                              @AuthenticationPrincipal AppUserDetails currentUser,
                              Model model) {
        populateCommonAdminAttributes(domainId, currentUser, model, "admin-domains");
        return "admin/domains";
    }

    @GetMapping("/stores")
    public String storesPage(@RequestParam(required = false) Long domainId,
                             @AuthenticationPrincipal AppUserDetails currentUser,
                             Model model) {
        populateCommonAdminAttributes(domainId, currentUser, model, "admin-stores");
        return "admin/stores";
    }

    @GetMapping("/types")
    public String typesPage(@RequestParam(required = false) Long domainId,
                            @AuthenticationPrincipal AppUserDetails currentUser,
                            Model model) {
        populateCommonAdminAttributes(domainId, currentUser, model, "admin-types");
        model.addAttribute("stores", storeService.findByDomainId(domainId));
        return "admin/types";
    }

    @GetMapping("/properties")
    public String propertiesPage(@RequestParam(required = false) Long domainId,
                                 @AuthenticationPrincipal AppUserDetails currentUser,
                                 Model model) {
        populateCommonAdminAttributes(domainId, currentUser, model, "admin-properties");
        model.addAttribute("stores", storeService.findByDomainId(domainId));
        model.addAttribute("propertyTypes", AppDocumentTypePropertyType.values());
        model.addAttribute("requiredFlags", AppDocumentTypePropertyRequired.values());
        return "admin/properties";
    }

    @GetMapping("/users")
    public String usersPage(@RequestParam(required = false) Long domainId,
                            @AuthenticationPrincipal AppUserDetails currentUser,
                            Model model) {
        populateCommonAdminAttributes(domainId, currentUser, model, "admin-users");
        model.addAttribute("allRoles", AppRoleName.values());
        model.addAttribute("availableStoreRoles", storeRoleRepository.findAllByDomainId(domainId));
        return "admin/users";
    }
}
