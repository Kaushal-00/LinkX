package com.linkx.backend.service;

import com.linkx.backend.dto.response.LinkAnalyticsResponse;
import com.linkx.backend.dto.response.DashboardStatisticsResponse;

public interface IAnalyticsService {

    LinkAnalyticsResponse getLinkAnalytics(Long linkId);

    DashboardStatisticsResponse getDashboardStatistics();

}