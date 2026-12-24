package com.linkx.backend.repository;

import com.linkx.backend.entity.LinkVisit;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface ILinkVisitRepository
        extends JpaRepository<LinkVisit, Long> {


    // Total Clicks for Individual Link

    long countByLink_Id(Long linkId);


    // Clicks Within a Time Range

    long countByLink_IdAndVisitedAtGreaterThanEqualAndVisitedAtLessThan(
            Long linkId,
            Instant start,
            Instant end
    );


    // Last Accessed Date and Time

    @Query("""
            SELECT MAX(v.visitedAt)
            FROM LinkVisit v
            WHERE v.link.id = :linkId
            """)
    Instant findLastAccessedAt(
            @Param("linkId") Long linkId
    );


    // Daily Click Analytics

    @Query(value = """
            SELECT
                DATE_FORMAT(visited_at, '%Y-%m-%d'),
                COUNT(*)
            FROM link_visits
            WHERE link_id = :linkId
            AND visited_at >= :start
            AND visited_at < :end
            GROUP BY DATE_FORMAT(visited_at, '%Y-%m-%d')
            ORDER BY DATE_FORMAT(visited_at, '%Y-%m-%d') ASC
            """, nativeQuery = true)
    List<Object[]> findDailyClicks(
            @Param("linkId") Long linkId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );


    // Browser Analytics

    @Query("""
            SELECT v.browser, COUNT(v)
            FROM LinkVisit v
            WHERE v.link.id = :linkId
            GROUP BY v.browser
            ORDER BY COUNT(v) DESC, v.browser ASC
            """)
    List<Object[]> findBrowserClicks(
            @Param("linkId") Long linkId
    );


    // Device Analytics

    @Query("""
            SELECT v.deviceType, COUNT(v)
            FROM LinkVisit v
            WHERE v.link.id = :linkId
            GROUP BY v.deviceType
            ORDER BY COUNT(v) DESC, v.deviceType ASC
            """)
    List<Object[]> findDeviceClicks(
            @Param("linkId") Long linkId
    );


    // Operating System Analytics

    @Query("""
            SELECT v.operatingSystem, COUNT(v)
            FROM LinkVisit v
            WHERE v.link.id = :linkId
            GROUP BY v.operatingSystem
            ORDER BY COUNT(v) DESC, v.operatingSystem ASC
            """)
    List<Object[]> findOperatingSystemClicks(
            @Param("linkId") Long linkId
    );


    // Referral Analytics

    @Query("""
            SELECT v.referrerHost, COUNT(v)
            FROM LinkVisit v
            WHERE v.link.id = :linkId
            GROUP BY v.referrerHost
            ORDER BY COUNT(v) DESC, v.referrerHost ASC
            """)
    List<Object[]> findReferrerClicks(
            @Param("linkId") Long linkId,
            Pageable pageable
    );


    // Total Clicks Across User's Non-deleted Links

    @Query("""
            SELECT COUNT(v)
            FROM LinkVisit v
            WHERE v.link.user.id = :userId
            AND v.link.deletedAt IS NULL
            """)
    long countTotalClicksByUserId(
            @Param("userId") Long userId
    );


    // User's Clicks Within a Time Range

    @Query("""
            SELECT COUNT(v)
            FROM LinkVisit v
            WHERE v.link.user.id = :userId
            AND v.link.deletedAt IS NULL
            AND v.visitedAt >= :start
            AND v.visitedAt < :end
            """)
    long countUserClicksBetween(
            @Param("userId") Long userId,
            @Param("start") Instant start,
            @Param("end") Instant end
    );


    // Count Clicks for Multiple Owned Links

    @Query("""
            SELECT v.link.id, COUNT(v)
            FROM LinkVisit v
            WHERE v.link.id IN :linkIds
            AND v.link.user.id = :userId
            AND v.link.deletedAt IS NULL
            GROUP BY v.link.id
            """)
    List<Object[]> countClicksForLinks(
            @Param("linkIds") List<Long> linkIds,
            @Param("userId") Long userId
    );
}