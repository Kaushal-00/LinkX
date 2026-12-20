package com.linkx.backend.service.impl;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.entity.Link;
import com.linkx.backend.exception.AliasAlreadyExistsException;
import com.linkx.backend.repository.ILinkRepository;
import com.linkx.backend.service.ILinkService;
import com.linkx.backend.util.AliasGenerator;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class LinkServiceImpl implements ILinkService {

    private final ILinkRepository linkRepository;
    private final AliasGenerator aliasGenerator;
    private final String baseUrl;


    // Constructor Injection

    public LinkServiceImpl(
            ILinkRepository linkRepository,
            AliasGenerator aliasGenerator,
            @Value("${linkx.base-url}") String baseUrl) {

        this.linkRepository = linkRepository;
        this.aliasGenerator = aliasGenerator;
        this.baseUrl = baseUrl;
    }


    // Create Shortened Link

    @Override
    public LinkResponse createLink(CreateLinkRequest request) {

        for (int attempt = 0; attempt < 3; attempt++) {

            String shortCode =
                    aliasGenerator.resolveAlias(request.customAlias());

            Link link = new Link(
                    request.originalUrl(),
                    shortCode,
                    request.title(),
                    request.expiresAt()
            );

            try {

                Link savedLink = linkRepository.saveAndFlush(link);

                return mapToResponse(savedLink);

            } catch (DataIntegrityViolationException e) {

                if (!isShortCodeConflict(e)) {
                    throw e;
                }

                if (request.customAlias() != null) {
                    throw new AliasAlreadyExistsException(shortCode);
                }

                // Retry with a new random short code
            }
        }

        throw new IllegalStateException(
                "Unable to create a unique shortened link"
        );
    }


    // Check Alias Availability

    @Override
    public boolean isAliasAvailable(String alias) {

        return aliasGenerator.isAliasAvailable(alias);
    }


    // Convert Entity to Response DTO

    private LinkResponse mapToResponse(Link link) {

        String shortUrl =
                baseUrl + "/r/" + link.getShortCode();

        return new LinkResponse(
                link.getId(),
                link.getOriginalUrl(),
                link.getShortCode(),
                shortUrl,
                link.getTitle(),
                link.isActive(),
                link.getExpiresAt(),
                link.getCreatedAt(),
                link.getUpdatedAt()
        );
    }


    // Check Short Code Unique Constraint Violation

    private boolean isShortCodeConflict(
            DataIntegrityViolationException exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof ConstraintViolationException violation) {

                String constraint = violation.getConstraintName();

                return constraint != null &&
                        (constraint.equalsIgnoreCase("uk_links_short_code")
                                || constraint.endsWith(".uk_links_short_code"));
            }

            cause = cause.getCause();
        }

        return false;
    }
}