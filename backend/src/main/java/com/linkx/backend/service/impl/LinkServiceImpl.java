package com.linkx.backend.service.impl;

import com.linkx.backend.dto.request.CreateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkRequest;
import com.linkx.backend.dto.request.UpdateLinkStatusRequest;
import com.linkx.backend.dto.response.LinkResponse;
import com.linkx.backend.dto.response.LinkPageResponse;
import com.linkx.backend.dto.response.RedirectLinkResponse;
import com.linkx.backend.entity.Link;
import com.linkx.backend.entity.User;
import com.linkx.backend.exception.AliasAlreadyExistsException;
import com.linkx.backend.exception.LinkNotFoundException;
import com.linkx.backend.exception.LinkUnavailableException;
import com.linkx.backend.repository.ILinkRepository;
import com.linkx.backend.repository.ILinkVisitRepository;
import com.linkx.backend.service.ILinkService;
import com.linkx.backend.service.IAuthService;
import com.linkx.backend.util.AliasGenerator;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

@Service
public class LinkServiceImpl implements ILinkService {

    private final ILinkRepository linkRepository;
    private final ILinkVisitRepository linkVisitRepository;
    private final AliasGenerator aliasGenerator;
    private final IAuthService authService;
    private final String baseUrl;


    // Constructor Injection

    @Autowired
    public LinkServiceImpl(
            ILinkRepository linkRepository,
            ILinkVisitRepository linkVisitRepository,
            AliasGenerator aliasGenerator,
            IAuthService authService,
            @Value("${linkx.base-url}") String baseUrl) {

        this.linkRepository = linkRepository;
        this.linkVisitRepository = linkVisitRepository;
        this.aliasGenerator = aliasGenerator;
        this.authService = authService;
        this.baseUrl = baseUrl;
    }


    // Create Shortened Link

    @Override
    public LinkResponse createLink(CreateLinkRequest request) {

        // Retrieve Authenticated User

        User user = authService.getAuthenticatedUser();


        for (int attempt = 0; attempt < 3; attempt++) {

            String shortCode =
                    aliasGenerator.resolveAlias(request.customAlias());

            Link link = new Link(
                    request.originalUrl(),
                    shortCode,
                    request.title(),
                    request.expiresAt(),
                    user
            );

            try {

                Link savedLink = linkRepository.saveAndFlush(link);

                return mapToResponse(savedLink, 0L);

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


    // Search, Filter, Sort and Paginate User Links

    @Override
    @Transactional(readOnly = true)
    public LinkPageResponse getMyLinks(
            String search,
            String status,
            int page,
            int size,
            String sort) {

        // Get currently authenticated user

        User user = authService.getAuthenticatedUser();


        // Prepare search and filter values

        String searchPattern = buildSearchPattern(search);

        String filterStatus =
                status.toUpperCase(Locale.ROOT);


        // Prepare sorting

        Sort sorting = getLinkSort(sort);


        // Prepare pagination

        Pageable pageable = PageRequest.of(
                page,
                size,
                sorting
        );


        // Retrieve matching links from database

        Page<Link> linkPage = linkRepository.searchLinks(
                user.getId(),
                searchPattern,
                filterStatus,
                Instant.now(),
                pageable
        );


        // Collect IDs of Links on Current Page

        List<Long> linkIds = new ArrayList<>();

        for (Link link : linkPage.getContent()) {

            linkIds.add(link.getId());
        }


        // Retrieve Click Counts in One Query

        Map<Long, Long> clicksByLink = new HashMap<>();

        if (!linkIds.isEmpty()) {

            List<Object[]> results =
                    linkVisitRepository.countClicksForLinks(
                            linkIds,
                            user.getId()
                    );

            for (Object[] row : results) {

                Long linkId = ((Number) row[0]).longValue();

                long clicks = ((Number) row[1]).longValue();

                clicksByLink.put(linkId, clicks);
            }
        }


        // Map Link Entities to Response DTOs

        List<LinkResponse> links = new ArrayList<>();

        for (Link link : linkPage.getContent()) {

            long clicks =
                    clicksByLink.getOrDefault(link.getId(), 0L);

            links.add(mapToResponse(link, clicks));
        }


        // Return links with pagination information

        return new LinkPageResponse(
                links,
                linkPage.getNumber(),
                linkPage.getSize(),
                linkPage.getTotalElements(),
                linkPage.getTotalPages(),
                linkPage.isFirst(),
                linkPage.isLast()
        );
    }


    // Retrieve Individual Owned Link

    @Override
    public LinkResponse getMyLink(Long id) {

        User user = authService.getAuthenticatedUser();

        Optional<Link> result =
                linkRepository.findByIdAndUser_IdAndDeletedAtIsNull(
                        id,
                        user.getId()
                );

        if (result.isEmpty()) {

            throw new LinkNotFoundException();
        }

        return mapToResponse(result.get());
    }


    // Retrieve Owned Link for Modification

    private Link getOwnedLinkForUpdate(Long id) {

        User user = authService.getAuthenticatedUser();

        Optional<Link> result =
                linkRepository.findOneByIdAndUser_IdAndDeletedAtIsNull(
                        id,
                        user.getId()
                );

        if (result.isEmpty()) {

            throw new LinkNotFoundException();
        }

        return result.get();
    }


    // Update Link Information

    @Transactional
    @Override
    public LinkResponse updateLink(
            Long id,
            UpdateLinkRequest request) {

        Link link = getOwnedLinkForUpdate(id);

        link.setOriginalUrl(request.originalUrl());

        link.setTitle(request.title());

        link.setExpiresAt(request.expiresAt());

        Link updatedLink =
                linkRepository.saveAndFlush(link);

        return mapToResponse(updatedLink);
    }


    // Update Link Active Status

    @Transactional
    @Override
    public LinkResponse updateLinkStatus(
            Long id,
            UpdateLinkStatusRequest request) {

        Link link = getOwnedLinkForUpdate(id);

        if (request.active() &&
                link.getExpiresAt() != null &&
                !link.getExpiresAt().isAfter(Instant.now())) {

            throw new LinkUnavailableException(
                    "Update the expiration date before activating this link"
            );
        }

        link.setActive(request.active());

        Link updatedLink =
                linkRepository.saveAndFlush(link);

        return mapToResponse(updatedLink);
    }


    // Delete Link

    @Transactional
    @Override
    public void deleteLink(Long id) {

        Link link = getOwnedLinkForUpdate(id);

        link.markDeleted();

        linkRepository.saveAndFlush(link);
    }


    // Check Alias Availability

    @Override
    public boolean isAliasAvailable(String alias) {

        return aliasGenerator.isAliasAvailable(alias);
    }


    // Suggest Random Short Alias

    @Override
    public String suggestAlias() {

        return aliasGenerator.resolveAlias(null);
    }


    // Get Original URL

    @Override
    public String getOriginalUrl(String shortCode) {

        return getRedirectLink(shortCode).originalUrl();
    }


    // Retrieve Link Information for Public Redirection

    @Override
    public RedirectLinkResponse getRedirectLink(String shortCode) {

        // Find Link Using Short Code

        Optional<Link> result =
                linkRepository.findByShortCode(shortCode);


        // Check Whether Link Exists

        if (result.isEmpty()) {

            throw new LinkNotFoundException(shortCode);
        }

        Link link = result.get();


        // Check Whether Link Has Been Deleted

        if (link.getDeletedAt() != null) {

            throw new LinkNotFoundException(shortCode);
        }


        // Check Whether Link Is Active

        if (!link.isActive()) {

            throw new LinkUnavailableException(
                    "This link is inactive"
            );
        }


        // Check Whether Link Has Expired

        if (link.getExpiresAt() != null
                && !link.getExpiresAt().isAfter(Instant.now())) {

            throw new LinkUnavailableException(
                    "This link has expired"
            );
        }


        // Return Required Link Information

        return new RedirectLinkResponse(
                link.getId(),
                link.getOriginalUrl()
        );
    }


    // Prepare Link Sorting

    private Sort getLinkSort(String sort) {

        if ("oldest".equalsIgnoreCase(sort)) {

            return Sort.by(
                    Sort.Direction.ASC,
                    "createdAt",
                    "id"
            );
        }

        if ("title".equalsIgnoreCase(sort)) {

            return Sort.by(
                    Sort.Direction.ASC,
                    "title",
                    "id"
            );
        }

        // Default: Newest First

        return Sort.by(
                Sort.Direction.DESC,
                "createdAt",
                "id"
        );
    }


    // Prepare Search Pattern

    private String buildSearchPattern(String search) {

        String keyword = search.strip()
                .toLowerCase(Locale.ROOT);

        keyword = keyword.replace("!", "!!");
        keyword = keyword.replace("%", "!%");
        keyword = keyword.replace("_", "!_");

        return "%" + keyword + "%";
    }


    // Map Individual Link Response

    private LinkResponse mapToResponse(Link link) {

        long totalClicks =
                linkVisitRepository.countByLink_Id(link.getId());

        return mapToResponse(link, totalClicks);
    }


    // Map Link Response With Known Click Count

    private LinkResponse mapToResponse(
            Link link,
            long totalClicks) {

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
                link.getUpdatedAt(),
                totalClicks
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