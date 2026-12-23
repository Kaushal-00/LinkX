package com.linkx.backend.dto.response;

public record DashboardStatisticsResponse(

        long totalLinks,

        long activeLinks,

        long inactiveLinks,

        long expiredLinks,

        long totalClicks,

        long todayClicks

) {
}