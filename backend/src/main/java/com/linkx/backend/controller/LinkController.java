package com.linkx.backend.controller;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkStatusRequest;
import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.dto.response.LinkPageResponse;
import com.linkx.backend.service.ILinkService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/links")
public class LinkController {

    private final ILinkService linkService;


    // Constructor Injection

    @Autowired
    public LinkController(ILinkService linkService) {

        this.linkService = linkService;
    }


    // Create Shortened Link

    @PostMapping
    public ResponseEntity<LinkResponse> createLink(
            @Valid @RequestBody CreateLinkRequest request) {

        LinkResponse response = linkService.createLink(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }


    // Check Custom Alias Availability

    @GetMapping("/availability")
    public ResponseEntity<Map<String, Object>> checkAliasAvailability(

            @RequestParam("alias")
            @Pattern(
                    regexp = "[a-zA-Z0-9_-]{3,50}",
                    message = "Invalid custom alias"
            )
            String alias) {

        boolean available = linkService.isAliasAvailable(alias);

        return ResponseEntity.ok(
                Map.of(
                        "alias", alias,
                        "available", available
                )
        );
    }


    // Suggest Random Short Alias

    @GetMapping("/suggest-alias")
    public ResponseEntity<Map<String, String>> suggestAlias() {

        String alias = linkService.suggestAlias();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(Map.of("alias", alias));
    }


    // Search, Filter, Sort and Paginate User Links

    @GetMapping
    public ResponseEntity<LinkPageResponse> getMyLinks(

            @RequestParam(defaultValue = "")
            @Size(max = 200, message = "Search cannot exceed 200 characters")
            String search,

            @RequestParam(defaultValue = "ALL")
            @Pattern(
                    regexp = "(?i)^(ALL|ACTIVE|INACTIVE|EXPIRED)$",
                    message = "Invalid link status"
            )
            String status,

            @RequestParam(defaultValue = "0")
            @Min(value = 0, message = "Page cannot be negative")
            @Max(value = 1000000, message = "Page number is too large")
            int page,

            @RequestParam(defaultValue = "10")
            @Min(value = 1, message = "Page size must be at least 1")
            @Max(value = 100, message = "Page size cannot exceed 100")
            int size,

            @RequestParam(defaultValue = "newest")
            @Pattern(
                    regexp = "(?i)^(newest|oldest|title)$",
                    message = "Invalid sorting option"
            )
            String sort) {

        LinkPageResponse response = linkService.getMyLinks(
                search,
                status,
                page,
                size,
                sort
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Retrieve Individual Link Owned by Current User

    @GetMapping("/{id}")
    public ResponseEntity<LinkResponse> getMyLink(
            @PathVariable("id") Long id) {

        LinkResponse response =
                linkService.getMyLink(id);

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Update Link Information

    @PutMapping("/{id}")
    public ResponseEntity<LinkResponse> updateLink(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateLinkRequest request) {

        LinkResponse response =
                linkService.updateLink(id, request);

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Activate or Deactivate Link

    @PatchMapping("/{id}/status")
    public ResponseEntity<LinkResponse> updateLinkStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateLinkStatusRequest request) {

        LinkResponse response =
                linkService.updateLinkStatus(id, request);

        return ResponseEntity
                .ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Delete Link

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLink(
            @PathVariable("id") Long id) {

        linkService.deleteLink(id);

        return ResponseEntity
                .noContent()
                .cacheControl(CacheControl.noStore())
                .build();
    }
}