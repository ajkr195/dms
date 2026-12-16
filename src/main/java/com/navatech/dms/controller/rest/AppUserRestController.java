package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.AppUserDto;
import com.navatech.dms.service.AppUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('SUPERUSER')")
@RequiredArgsConstructor
public class AppUserRestController {

    private final AppUserService userService;

    @GetMapping
    public PagedModel<AppUserDto> listUsers(@RequestParam(required = false) Long domainId,
                                            @RequestParam(required = false) Boolean enabled,
                                            @RequestParam(required = false) String search,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size,
                                            @RequestParam(defaultValue = "id") String sortBy,
                                            @RequestParam(defaultValue = "asc") String sortDir) {
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return new PagedModel<>(userService.searchUsers(domainId, enabled, search, pageable));
    }

    @GetMapping("/{id}")
    public AppUserDto getUser(@PathVariable Long id) {
        return userService.getById(id);
    }

    @PostMapping
    public AppUserDto createUser(@Valid @RequestBody AppUserDto dto) {
        return userService.createBySuperUser(dto);
    }

    @PutMapping("/{id}")
    public AppUserDto updateUser(@PathVariable Long id, @Valid @RequestBody AppUserDto dto) {
        return userService.updateBySuperUser(id, dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
