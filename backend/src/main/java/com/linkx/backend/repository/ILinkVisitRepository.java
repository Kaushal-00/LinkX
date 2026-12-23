package com.linkx.backend.repository;

import com.linkx.backend.entity.LinkVisit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
public interface ILinkVisitRepository
        extends JpaRepository<LinkVisit, Long> {


    // Count Total Visits for a Link

    long countByLink_Id(Long linkId);


    // Count Visits Within a Time Range

    long countByLink_IdAndVisitedAtGreaterThanEqualAndVisitedAtLessThan(
            Long linkId,
            Instant start,
            Instant end
    );
}