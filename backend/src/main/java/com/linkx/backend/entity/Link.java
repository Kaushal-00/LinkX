package com.linkx.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(
        name = "links",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_links_short_code",
                        columnNames = "short_code"
                )
        }
)
public class Link {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "original_url",
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String originalUrl;

    @Column(
            name = "short_code",
            nullable = false,
            length = 50,
            updatable = false,
            columnDefinition = "VARCHAR(50) CHARACTER SET ascii COLLATE ascii_bin"
    )
    private String shortCode;

    @Column(name = "title", length = 255)
    private String title;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "created_at",
            nullable = false,
            updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;


    // Link Owner

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "user_id",
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_links_user")
    )
    private User user;


    // Default constructor required by JPA

    protected Link() {
    }


    // Parameterized constructor

    public Link(
            String originalUrl,
            String shortCode,
            String title,
            Instant expiresAt,
            User user) {

        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.title = title;
        this.expiresAt = expiresAt;
        this.active = true;
        this.user = java.util.Objects.requireNonNull(user);
    }


    // Lifecycle callbacks

    @PrePersist
    protected void onCreate() {

        Instant now = Instant.now();

        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = Instant.now();
    }


    // Getters

    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getTitle() {
        return title;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public User getUser() {

        return user;
    }

    public Instant getDeletedAt() {

        return deletedAt;
    }


    // Setters

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setExpiresAt(Instant expiresAt) {
        this.expiresAt = expiresAt;
    }


    public void markDeleted() {

        this.deletedAt = Instant.now();

        this.active = false;
    }
}