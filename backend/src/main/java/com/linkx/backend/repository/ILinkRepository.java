package com.linkx.backend.repository;

import com.linkx.backend.entity.Link;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.List;
import java.util.Optional;

public interface ILinkRepository
        extends JpaRepository<Link, Long> {

    Optional<Link> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    List<Link> findAllByUser_IdAndDeletedAtIsNullOrderByCreatedAtDescIdDesc(
            Long userId
    );

    Optional<Link> findByIdAndUser_IdAndDeletedAtIsNull(
            Long id,
            Long userId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Link> findOneByIdAndUser_IdAndDeletedAtIsNull(
            Long id,
            Long userId
    );
}