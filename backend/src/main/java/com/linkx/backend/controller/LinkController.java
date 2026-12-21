package com.linkx.backend.controller;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.service.ILinkService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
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
}