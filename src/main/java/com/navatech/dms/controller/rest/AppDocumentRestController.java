package com.navatech.dms.controller.rest;

import com.navatech.dms.dto.AppDocumentDto;
import com.navatech.dms.entity.AppDocumentVersion;
import com.navatech.dms.security.AppUserDetails;
import com.navatech.dms.service.AppDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class AppDocumentRestController {

    private final AppDocumentService documentService;

    @GetMapping
    public PagedModel<AppDocumentDto> listDocuments(@RequestParam(required = false) Long domainId,
                                                    @RequestParam(required = false) Long storeId,
                                                    @RequestParam(required = false) Long typeId,
                                                    @RequestParam(required = false) String search,
                                                    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "10") int size,
                                                    @RequestParam(defaultValue = "updatedAt") String sortBy,
                                                    @RequestParam(defaultValue = "desc") String sortDir,
                                                    @AuthenticationPrincipal AppUserDetails currentUser) {
        Sort sort = "desc".equalsIgnoreCase(sortDir) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        return new PagedModel<>(documentService.searchDocuments(domainId, storeId, typeId, search, currentUser, pageable));
    }

    @GetMapping("/{id}")
    public AppDocumentDto getDocumentDetails(@PathVariable Long id,
                                             @AuthenticationPrincipal AppUserDetails currentUser) {
        return documentService.getDocumentDetails(id, currentUser);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AppDocumentDto uploadDocument(@RequestParam("documentTypeId") Long documentTypeId,
                                         @RequestParam("title") String title,
                                         @RequestParam(value = "description", required = false) String description,
                                         @RequestParam(value = "file", required = false) MultipartFile file,
                                         @RequestParam Map<String, String> allParams,
                                         @AuthenticationPrincipal AppUserDetails currentUser) {
        Map<Long, String> propertyMap = extractPropertyValues(allParams);
        return documentService.uploadNewDocument(documentTypeId, title, description, propertyMap, file, currentUser);
    }

    @PostMapping(value = "/{id}/edit", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public AppDocumentDto editDocumentVersion(@PathVariable Long id,
                                              @RequestParam(value = "documentTypeId", required = false) Long documentTypeId,
                                              @RequestParam("title") String title,
                                              @RequestParam(value = "description", required = false) String description,
                                              @RequestParam(value = "changeSummary", required = false) String changeSummary,
                                              @RequestParam(value = "file", required = false) MultipartFile file,
                                              @RequestParam Map<String, String> allParams,
                                              @AuthenticationPrincipal AppUserDetails currentUser) {
        Map<Long, String> propertyMap = extractPropertyValues(allParams);
        return documentService.editDocumentCreateNewVersion(
                id, documentTypeId, title, description, changeSummary, propertyMap, file, currentUser);
    }

    @GetMapping("/versions/{versionId}/download")
    public ResponseEntity<byte[]> downloadVersion(@PathVariable Long versionId,
                                                  @AuthenticationPrincipal AppUserDetails currentUser) {
        AppDocumentVersion version = documentService.getVersionForDownload(versionId, currentUser);
        String encodedName = URLEncoder.encode(version.getFileName(), StandardCharsets.UTF_8).replace("+", "%20");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(version.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encodedName)
                .contentLength(version.getFileSize())
                .body(version.getFileContent());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id,
                                               @AuthenticationPrincipal AppUserDetails currentUser) {
        documentService.deleteDocument(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    private Map<Long, String> extractPropertyValues(Map<String, String> allParams) {
        Map<Long, String> map = new HashMap<>();
        for (Map.Entry<String, String> entry : allParams.entrySet()) {
            if (entry.getKey().startsWith("prop_")) {
                Long propId = Long.parseLong(entry.getKey().substring(5));
                map.put(propId, entry.getValue());
            }
        }
        return map;
    }
}
