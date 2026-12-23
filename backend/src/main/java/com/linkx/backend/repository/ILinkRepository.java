package com.linkx.backend.repository;

import com.linkx.backend.entity.Link;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface ILinkRepository extends JpaRepository<Link, Long> {

    Optional<Link> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);


    // Find individual link belonging to the user

    Optional<Link> findByIdAndUser_IdAndDeletedAtIsNull(
            Long id,
            Long userId
    );


    // Find and lock a link before modification

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Link> findOneByIdAndUser_IdAndDeletedAtIsNull(
            Long id,
            Long userId
    );


    // Search, Filter, Sort and Paginate Links

    @Query("""
            SELECT l FROM Link l
            WHERE l.user.id = :userId
            AND l.deletedAt IS NULL

            AND (
                LOWER(l.title) LIKE :searchPattern ESCAPE '!'
                OR LOWER(l.shortCode) LIKE :searchPattern ESCAPE '!'
                OR LOWER(l.originalUrl) LIKE :searchPattern ESCAPE '!'
            )

            AND (
                :status = 'ALL'

                OR (
                    :status = 'ACTIVE'
                    AND l.active = true
                    AND (l.expiresAt IS NULL OR l.expiresAt > :now)
                )

                OR (
                    :status = 'INACTIVE'
                    AND l.active = false
                    AND (l.expiresAt IS NULL OR l.expiresAt > :now)
                )

                OR (
                    :status = 'EXPIRED'
                    AND l.expiresAt <= :now
                )
            )
            """)
    Page<Link> searchLinks(
            @Param("userId") Long userId,
            @Param("searchPattern") String searchPattern,
            @Param("status") String status,
            @Param("now") Instant now,
            Pageable pageable
    );


    // Total Links Belonging to User

    long countByUser_IdAndDeletedAtIsNull(Long userId);


    // Count Active and Non-expired Links

    @Query("""
            SELECT COUNT(l)
            FROM Link l
            WHERE l.user.id = :userId
            AND l.deletedAt IS NULL
            AND l.active = true
            AND (l.expiresAt IS NULL OR l.expiresAt > :now)
            """)
    long countActiveLinksByUserId(
            @Param("userId") Long userId,
            @Param("now") Instant now
    );


    // Count Expired Links

    @Query("""
            SELECT COUNT(l)
            FROM Link l
            WHERE l.user.id = :userId
            AND l.deletedAt IS NULL
            AND l.expiresAt <= :now
            """)
    long countExpiredLinksByUserId(
            @Param("userId") Long userId,
            @Param("now") Instant now
    );
}