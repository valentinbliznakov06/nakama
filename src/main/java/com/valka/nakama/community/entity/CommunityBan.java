package com.valka.nakama.community.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "community_bans")
public class CommunityBan {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    private Community community;

    @Column(nullable = false)
    private UUID bannedUserId;

    @Column(nullable = false)
    private UUID bannedBy;

    @Column(nullable = false)
    private LocalDateTime bannedAt;

    private LocalDateTime expiresAt;

    @PrePersist
    protected void onCreate() {
        this.bannedAt = LocalDateTime.now();
    }
}
