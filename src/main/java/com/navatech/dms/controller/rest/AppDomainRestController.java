package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.AppDomainDto;
import com.navatech.dms.service.AppDomainService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/domains")
@RequiredArgsConstructor
public class AppDomainRestController {

    private final AppDomainService domainService;

    @GetMapping
    public PagedModel<AppDomainDto> listDomains(@RequestParam(required = false) String search,
                                                @RequestParam(required = false) String location,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(defaultValue = "id") String sortBy,
                                                @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return new PagedModel<>(domainService.searchDomains(search, location, pageable));
    }

    @GetMapping("/all")
    public List<AppDomainDto> getAllDomains() {
        return domainService.findAllDomains();
    }

    @GetMapping("/{id}")
    public AppDomainDto getDomain(@PathVariable Long id) {
        return domainService.getById(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDomainDto createDomain(@Valid @RequestBody AppDomainDto dto) {
        return domainService.create(dto);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public AppDomainDto updateDomain(@PathVariable Long id, @Valid @RequestBody AppDomainDto dto) {
        return domainService.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('SUPERUSER')")
    public ResponseEntity<Void> deleteDomain(@PathVariable Long id) {
        domainService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
