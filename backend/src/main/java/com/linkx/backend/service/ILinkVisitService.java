package com.linkx.backend.service;

public interface ILinkVisitService {

    void recordVisit(
            Long linkId,
            String userAgent,
            String referer
    );
}