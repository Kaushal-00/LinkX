package com.linkx.backend.dto.response;

import java.time.Instant;
import java.util.List;

public record LinkAnalyticsResponse(

        Long linkId,

        String title,

        String shortUrl,

        long totalClicks,

        long todayClicks,

        long last7DaysClicks,

        long last30DaysClicks,

        Instant lastAccessedAt,

        List<DailyClickResponse> dailyClicks,

        List<CategoryClickResponse> browsers,

        List<CategoryClickResponse> devices,

        List<CategoryClickResponse> operatingSystems,

        List<CategoryClickResponse> referrers

) {
}