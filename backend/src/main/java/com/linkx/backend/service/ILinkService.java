package com.linkx.backend.service;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.response.LinkResponse;

public interface ILinkService {

    LinkResponse createLink(CreateLinkRequest request);

    boolean isAliasAvailable(String alias);

    String getOriginalUrl(String shortCode);
}