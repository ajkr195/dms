package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.AppDocumentTypeDto;
import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDocumentTypeService;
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

@RestController
@RequestMapping("/api/types")
@RequiredArgsConstructor
public class AppDocumentTypeRestController {

    private final AppDocumentTypeService typeService;

    @GetMapping
    public PagedModel<AppDocumentTypeDto> listTypes(@RequestParam(required = false) Long domainId,
                                                    @RequestParam(required = false) Long storeId,
                                                    @RequestParam(required = false) String search,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(defaultValue = "id") String sortBy,
                                                    @RequestParam(defaultValue = "asc") String sortDir,
                                                    @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return new PagedModel<>(typeService.searchTypes(effectiveDomainId, storeId, search, pageable));
    }

    @GetMapping("/{id}")
    public AppDocumentTypeDto getType(@PathVariable Long id) {
        return typeService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDocumentTypeDto createType(@Valid @RequestBody AppDocumentTypeDto dto) {
        return typeService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDocumentTypeDto updateType(@PathVariable Long id, @Valid @RequestBody AppDocumentTypeDto dto) {
        return typeService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public ResponseEntity<Void> deleteType(@PathVariable Long id) {
        typeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
