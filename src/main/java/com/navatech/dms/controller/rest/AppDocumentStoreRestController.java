package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.AppDocumentStoreDto;
import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDocumentStoreService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stores")
@RequiredArgsConstructor
public class AppDocumentStoreRestController {

    private final AppDocumentStoreService storeService;

    @GetMapping
    public PagedModel<AppDocumentStoreDto> listStores(@RequestParam(required = false) Long domainId,
                                                      @RequestParam(required = false) String search,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "10") int size,
                                                      @RequestParam(defaultValue = "id") String sortBy,
                                                      @RequestParam(defaultValue = "asc") String sortDir,
                                                      @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return new PagedModel<>(storeService.searchStores(effectiveDomainId, search, pageable));
    }

    @GetMapping("/by-domain")
    public List<AppDocumentStoreDto> getByDomain(@RequestParam(required = false) Long domainId,
                                                 @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();
        return storeService.findByDomainId(effectiveDomainId);
    }

    @GetMapping("/{id}")
    public AppDocumentStoreDto getStore(@PathVariable Long id) {
        return storeService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDocumentStoreDto createStore(@Valid @RequestBody AppDocumentStoreDto dto) {
        return storeService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDocumentStoreDto updateStore(@PathVariable Long id, @Valid @RequestBody AppDocumentStoreDto dto) {
        return storeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public ResponseEntity<Void> deleteStore(@PathVariable Long id) {
        storeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
