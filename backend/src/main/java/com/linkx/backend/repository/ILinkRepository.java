package com.linkx.backend.repository;

import com.linkx.backend.entity.Link;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ILinkRepository
        extends JpaRepository<Link, Long> {

    Optional<Link> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    List<Link> findAllByUser_IdOrderByCreatedAtDescIdDesc(Long userId);

    Optional<Link> findByIdAndUser_Id(Long id, Long userId);
}