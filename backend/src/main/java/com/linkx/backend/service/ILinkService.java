package com.linkx.backend.service;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkStatusRequest;
import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.dto.response.LinkPageResponse;
import com.linkx.backend.dto.response.RedirectLinkResponse;

public interface ILinkService {

    LinkResponse createLink(CreateLinkRequest request);

    boolean isAliasAvailable(String alias);

    String getOriginalUrl(String shortCode);

    RedirectLinkResponse getRedirectLink(String shortCode);

    LinkPageResponse getMyLinks(
            String search,
            String status,
            int page,
            int size,
            String sort
    );

    LinkResponse getMyLink(Long id);

    LinkResponse updateLink(
            Long id,
            UpdateLinkRequest request
    );

    LinkResponse updateLinkStatus(
            Long id,
            UpdateLinkStatusRequest request
    );

    void deleteLink(Long id);

    String suggestAlias();

}