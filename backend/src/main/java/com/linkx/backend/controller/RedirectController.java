package com.linkx.backend.controller;

import com.linkx.backend.dto.response.RedirectLinkResponse;
import com.linkx.backend.service.ILinkService;
import com.linkx.backend.service.ILinkVisitService;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
public class RedirectController {

    private static final Logger logger =
            LoggerFactory.getLogger(RedirectController.class);

    private final ILinkService linkService;

    private final ILinkVisitService linkVisitService;


    // Constructor Injection

    @Autowired
    public RedirectController(
            ILinkService linkService,
            ILinkVisitService linkVisitService) {

        this.linkService = linkService;
        this.linkVisitService = linkVisitService;
    }


    // Redirect to Original URL

    @GetMapping("/r/{shortCode}")
    public ResponseEntity<Void> redirect(
            @PathVariable String shortCode,
            HttpServletRequest request) {

        // Retrieve and Validate Link

        RedirectLinkResponse link =
                linkService.getRedirectLink(shortCode);


        // Prepare Redirection Response

        ResponseEntity<Void> response =
                ResponseEntity.status(HttpStatus.FOUND)
                        .location(URI.create(link.originalUrl()))
                        .cacheControl(CacheControl.noStore())
                        .build();


        // Record Only GET Visits

        if ("GET".equals(request.getMethod())) {

            try {

                // Extract Request Headers

                String userAgent =
                        request.getHeader("User-Agent");

                String referer =
                        request.getHeader("Referer");


                // Record Visit

                linkVisitService.recordVisit(
                        link.linkId(),
                        userAgent,
                        referer
                );

            } catch (RuntimeException e) {

                logger.warn(
                        "Unable to record visit for link ID {}. Error type: {}",
                        link.linkId(),
                        e.getClass().getSimpleName()
                );
            }
        }


        // Return Redirection Response

        return response;
    }
}