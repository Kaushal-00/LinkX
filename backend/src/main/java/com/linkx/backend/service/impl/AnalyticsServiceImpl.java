package com.linkx.backend.service.impl;

import com.linkx.backend.dto.response.CategoryClickResponse;
import com.linkx.backend.dto.response.DailyClickResponse;
import com.linkx.backend.dto.response.DashboardStatisticsResponse;
import com.linkx.backend.dto.response.LinkAnalyticsResponse;
import com.linkx.backend.dto.response.LinkResponse;

import com.linkx.backend.entity.User;

import com.linkx.backend.repository.ILinkRepository;
import com.linkx.backend.repository.ILinkVisitRepository;

import com.linkx.backend.service.IAnalyticsService;
import com.linkx.backend.service.IAuthService;
import com.linkx.backend.service.ILinkService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AnalyticsServiceImpl implements IAnalyticsService {

    private final ILinkRepository linkRepository;

    private final ILinkVisitRepository linkVisitRepository;

    private final ILinkService linkService;

    private final IAuthService authService;


    // Constructor Injection

    @Autowired
    public AnalyticsServiceImpl(
            ILinkRepository linkRepository,
            ILinkVisitRepository linkVisitRepository,
            ILinkService linkService,
            IAuthService authService) {

        this.linkRepository = linkRepository;
        this.linkVisitRepository = linkVisitRepository;
        this.linkService = linkService;
        this.authService = authService;
    }


    // Get Individual Link Analytics

    @Override
    public LinkAnalyticsResponse getLinkAnalytics(Long linkId) {

        // Verify Ownership

        LinkResponse link = linkService.getMyLink(linkId);


        // Prepare Date Range

        LocalDate today = LocalDate.now(ZoneOffset.UTC);

        LocalDate startDate = today.minusDays(29);

        LocalDate last7DaysStartDate = today.minusDays(6);

        Instant start = startDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant end = today.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();


        // Get Total Clicks

        long totalClicks =
                linkVisitRepository.countByLink_Id(linkId);


        // Get Last Accessed Time

        Instant lastAccessedAt =
                linkVisitRepository.findLastAccessedAt(linkId);


        // Get Daily Click Counts

        List<DailyClickResponse> dailyClicks =
                getDailyClicks(
                        linkId,
                        startDate,
                        today,
                        start,
                        end
                );


        // Calculate Today's, Weekly and Monthly Clicks

        long todayClicks = 0;

        long last7DaysClicks = 0;

        long last30DaysClicks = 0;

        for (DailyClickResponse daily : dailyClicks) {

            last30DaysClicks += daily.clicks();

            if (daily.date().equals(today)) {

                todayClicks = daily.clicks();
            }

            if (!daily.date().isBefore(last7DaysStartDate)) {

                last7DaysClicks += daily.clicks();
            }
        }


        // Get Browser Analytics

        List<CategoryClickResponse> browsers =
                mapCategoryClicks(
                        linkVisitRepository.findBrowserClicks(linkId)
                );


        // Get Device Analytics

        List<CategoryClickResponse> devices =
                mapCategoryClicks(
                        linkVisitRepository.findDeviceClicks(linkId)
                );


        // Get Operating System Analytics

        List<CategoryClickResponse> operatingSystems =
                mapCategoryClicks(
                        linkVisitRepository.findOperatingSystemClicks(linkId)
                );


        // Get Top 10 Referral Sources

        List<CategoryClickResponse> referrers =
                mapCategoryClicks(
                        linkVisitRepository.findReferrerClicks(
                                linkId,
                                PageRequest.of(0, 10)
                        )
                );


        // Return Analytics Response

        return new LinkAnalyticsResponse(
                link.id(),
                link.title(),
                link.shortUrl(),
                totalClicks,
                todayClicks,
                last7DaysClicks,
                last30DaysClicks,
                lastAccessedAt,
                dailyClicks,
                browsers,
                devices,
                operatingSystems,
                referrers
        );
    }


    // Get Dashboard Statistics

    @Override
    public DashboardStatisticsResponse getDashboardStatistics() {

        User user = authService.getAuthenticatedUser();

        Long userId = user.getId();

        Instant now = Instant.now();


        // Count Total Links

        long totalLinks =
                linkRepository.countByUser_IdAndDeletedAtIsNull(userId);


        // Count Active Links

        long activeLinks =
                linkRepository.countActiveLinksByUserId(
                        userId,
                        now
                );


        // Count Expired Links

        long expiredLinks =
                linkRepository.countExpiredLinksByUserId(
                        userId,
                        now
                );


        // Calculate Inactive Links

        long inactiveLinks =
                totalLinks - activeLinks - expiredLinks;


        // Count Total Clicks

        long totalClicks =
                linkVisitRepository.countTotalClicksByUserId(userId);


        // Prepare Today's Date Range

        LocalDate today = now.atOffset(ZoneOffset.UTC)
                .toLocalDate();

        Instant start = today
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant end = today.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();


        // Count Today's Clicks

        long todayClicks =
                linkVisitRepository.countUserClicksBetween(
                        userId,
                        start,
                        end
                );


        // Return Dashboard Response

        return new DashboardStatisticsResponse(
                totalLinks,
                activeLinks,
                inactiveLinks,
                expiredLinks,
                totalClicks,
                todayClicks
        );
    }


    // Prepare Daily Click Data

    private List<DailyClickResponse> getDailyClicks(
            Long linkId,
            LocalDate startDate,
            LocalDate endDate,
            Instant start,
            Instant end) {

        List<Object[]> results =
                linkVisitRepository.findDailyClicks(
                        linkId,
                        start,
                        end
                );

        Map<LocalDate, Long> clicksByDate = new HashMap<>();


        // Convert Database Results into Map

        for (Object[] row : results) {

            LocalDate date =
                    LocalDate.parse(row[0].toString());

            long clicks =
                    ((Number) row[1]).longValue();

            clicksByDate.put(date, clicks);
        }


        // Prepare Daily Clicks Including Zero-click Dates

        List<DailyClickResponse> dailyClicks =
                new ArrayList<>();

        LocalDate date = startDate;

        while (!date.isAfter(endDate)) {

            long clicks =
                    clicksByDate.getOrDefault(date, 0L);

            dailyClicks.add(
                    new DailyClickResponse(date, clicks)
            );

            date = date.plusDays(1);
        }

        return dailyClicks;
    }


    // Convert Category Query Results into DTOs

    private List<CategoryClickResponse> mapCategoryClicks(
            List<Object[]> results) {

        List<CategoryClickResponse> categories =
                new ArrayList<>();

        for (Object[] row : results) {

            String category;

            if (row[0] == null) {

                category = "Direct / Unknown";

            } else {

                category = row[0].toString();
            }

            long clicks =
                    ((Number) row[1]).longValue();

            categories.add(
                    new CategoryClickResponse(
                            category,
                            clicks
                    )
            );
        }

        return categories;
    }
}