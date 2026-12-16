package com.navatech.dms.controller.web;

import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDocumentStoreService;
import com.navatech.dms.service.AppDocumentTypeService;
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
public class DocumentWebController {

    private final AppDomainService domainService;
    private final AppDocumentStoreService storeService;
    private final AppDocumentTypeService typeService;
    private final DashboardAnalyticsService analyticsService;

    @GetMapping("/documents")
    public String documentsPage(@RequestParam(required = false) Long domainId,
                                @RequestParam(required = false) Long storeId,
                                @RequestParam(required = false) Long typeId,
                                @RequestParam(required = false) String search,
                                @RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(defaultValue = "updatedAt") String sortBy,
                                @RequestParam(defaultValue = "desc") String sortDir,
                                @AuthenticationPrincipal AppUserDetails currentUser,
                                Model model) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("domains", domainService.findAllDomains());
        model.addAttribute("stores", storeService.findByDomainId(effectiveDomainId));
        model.addAttribute("types", typeService.findAllByDomainId(effectiveDomainId));
        model.addAttribute("selectedDomainId", effectiveDomainId);
        model.addAttribute("selectedStoreId", storeId);
        model.addAttribute("selectedTypeId", typeId);
        model.addAttribute("search", search != null ? search : "");
        model.addAttribute("page", page);
        model.addAttribute("size", size);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("stats", analyticsService.getStats(effectiveDomainId));
        model.addAttribute("activePage", "documents");
        return "documents";
    }
}
