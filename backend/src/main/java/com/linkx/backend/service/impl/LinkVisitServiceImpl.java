package com.linkx.backend.service.impl;

import com.linkx.backend.entity.Link;
import com.linkx.backend.entity.LinkVisit;
import com.linkx.backend.repository.ILinkRepository;
import com.linkx.backend.repository.ILinkVisitRepository;
import com.linkx.backend.service.ILinkVisitService;
import com.linkx.backend.util.VisitorInfoDetector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class LinkVisitServiceImpl implements ILinkVisitService {

    private final ILinkRepository linkRepository;

    private final ILinkVisitRepository linkVisitRepository;


    // Constructor Injection

    @Autowired
    public LinkVisitServiceImpl(
            ILinkRepository linkRepository,
            ILinkVisitRepository linkVisitRepository) {

        this.linkRepository = linkRepository;
        this.linkVisitRepository = linkVisitRepository;
    }


    // Record Link Visit

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordVisit(
            Long linkId,
            String userAgent,
            String referer) {

        // Get Visit Timestamp

        Instant visitedAt = Instant.now();


        // Detect Visitor Information

        String browser =
                VisitorInfoDetector.detectBrowser(userAgent);

        String deviceType =
                VisitorInfoDetector.detectDeviceType(userAgent);

        String operatingSystem =
                VisitorInfoDetector.detectOperatingSystem(userAgent);

        String referrerHost =
                VisitorInfoDetector.extractReferrerHost(referer);


        // Get Reference to Existing Link

        Link link = linkRepository.getReferenceById(linkId);


        // Create Visit Entity

        LinkVisit visit = new LinkVisit(
                link,
                visitedAt,
                browser,
                deviceType,
                operatingSystem,
                referrerHost
        );


        // Save Visit

        linkVisitRepository.save(visit);
    }
}