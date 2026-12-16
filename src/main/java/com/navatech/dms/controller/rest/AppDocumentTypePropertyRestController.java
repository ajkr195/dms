package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.AppDocumentTypePropertyDto;
import com.navatech.dms.enums.AppDocumentTypePropertyRequired;
import com.navatech.dms.enums.AppDocumentTypePropertyType;
import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDocumentTypePropertyService;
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
@RequestMapping("/api/properties")
@RequiredArgsConstructor
public class AppDocumentTypePropertyRestController {

    private final AppDocumentTypePropertyService propertyService;

    @GetMapping
    public PagedModel<AppDocumentTypePropertyDto> listProperties(
            @RequestParam(required = false) Long domainId,
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) AppDocumentTypePropertyType propertyType,
            @RequestParam(required = false) AppDocumentTypePropertyRequired required,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @AuthenticationPrincipal AppUserDetails currentUser) {
        Long effectiveDomainId = currentUser.isSuperUser() ? domainId : currentUser.getDomainId();
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return new PagedModel<>(propertyService.searchProperties(effectiveDomainId, typeId, propertyType, required, search, pageable));
    }

    @GetMapping("/by-type/{typeId}")
    public List<AppDocumentTypePropertyDto> getByType(@PathVariable Long typeId) {
        return propertyService.findByTypeId(typeId);
    }

    @GetMapping("/{id}")
    public AppDocumentTypePropertyDto getProperty(@PathVariable Long id) {
        return propertyService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDocumentTypePropertyDto createProperty(@Valid @RequestBody AppDocumentTypePropertyDto dto) {
        return propertyService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDocumentTypePropertyDto updateProperty(@PathVariable Long id, @Valid @RequestBody AppDocumentTypePropertyDto dto) {
        return propertyService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public ResponseEntity<Void> deleteProperty(@PathVariable Long id) {
        propertyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
