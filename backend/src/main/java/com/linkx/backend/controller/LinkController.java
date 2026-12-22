package com.linkx.backend.controller;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkStatusRequest;
import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.service.ILinkService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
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


    // Retrieve All Links Owned by Current User

    @GetMapping
    public ResponseEntity<List<LinkResponse>> getMyLinks() {

        List<LinkResponse> response =
                linkService.getMyLinks();

        return ResponseEntity
                .ok()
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