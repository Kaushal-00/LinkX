package com.linkx.backend.controller;

import com.linkx.backend.dto.response.LinkAnalyticsResponse;
import com.linkx.backend.dto.response.DashboardStatisticsResponse;
import com.linkx.backend.service.IAnalyticsService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class AnalyticsController {

    private final IAnalyticsService analyticsService;


    // Constructor Injection

    @Autowired
    public AnalyticsController(
            IAnalyticsService analyticsService) {

        this.analyticsService = analyticsService;
    }


    // Individual Link Analytics

    @GetMapping("/links/{id}/analytics")
    public ResponseEntity<LinkAnalyticsResponse> getLinkAnalytics(
            @PathVariable Long id) {

        LinkAnalyticsResponse response =
                analyticsService.getLinkAnalytics(id);

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }


    // Dashboard Statistics

    @GetMapping("/dashboard/statistics")
    public ResponseEntity<DashboardStatisticsResponse>
    getDashboardStatistics() {

        DashboardStatisticsResponse response =
                analyticsService.getDashboardStatistics();

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(response);
    }
}