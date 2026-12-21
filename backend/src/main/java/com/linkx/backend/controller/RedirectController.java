package com.linkx.backend.controller;

import com.linkx.backend.service.ILinkService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/r")
public class RedirectController {

    private final ILinkService linkService;


    // Constructor Injection

    @Autowired
    public RedirectController(ILinkService linkService) {
        this.linkService = linkService;
    }


    // Redirect to Original URL

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable("shortCode") String shortCode) {

        // Retrieve the original URL
        String originalUrl =
                linkService.getOriginalUrl(shortCode);

        // Convert URL string into URI
        URI destination = URI.create(originalUrl);

        // Return HTTP 302 redirect response
        return ResponseEntity
                .status(HttpStatus.FOUND)
                .location(destination)
                .cacheControl(CacheControl.noStore())
                .build();
    }
}