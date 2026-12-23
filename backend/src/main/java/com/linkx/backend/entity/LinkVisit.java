package com.linkx.backend.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(
        name = "link_visits",
        indexes = {
                @Index(
                        name = "idx_link_visits_link_visited_at",
                        columnList = "link_id, visited_at"
                )
        }
)
public class LinkVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "link_id",
            nullable = false,
            updatable = false,
            foreignKey = @ForeignKey(
                    name = "fk_link_visits_link"
            )
    )
    private Link link;


    @Column(
            name = "visited_at",
            nullable = false,
            updatable = false
    )
    private Instant visitedAt;


    @Column(
            name = "browser",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String browser;


    @Column(
            name = "device_type",
            nullable = false,
            length = 20,
            updatable = false
    )
    private String deviceType;


    @Column(
            name = "operating_system",
            nullable = false,
            length = 50,
            updatable = false
    )
    private String operatingSystem;


    @Column(
            name = "referrer_host",
            length = 253,
            updatable = false
    )
    private String referrerHost;


    // Default Constructor

    public LinkVisit() {
    }


    // Parameterized Constructor

    public LinkVisit(
            Link link,
            Instant visitedAt,
            String browser,
            String deviceType,
            String operatingSystem,
            String referrerHost) {

        this.link = link;
        this.visitedAt = visitedAt;
        this.browser = browser;
        this.deviceType = deviceType;
        this.operatingSystem = operatingSystem;
        this.referrerHost = referrerHost;
    }


    // Getters

    public Long getId() {
        return id;
    }

    public Link getLink() {
        return link;
    }

    public Instant getVisitedAt() {
        return visitedAt;
    }

    public String getBrowser() {
        return browser;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public String getOperatingSystem() {
        return operatingSystem;
    }

    public String getReferrerHost() {
        return referrerHost;
    }
}