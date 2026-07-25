package com.valka.nakama.community.entity;

import com.valka.nakama.community.enums.CommunityJoinRequestStatus;
import jakarta.persistence.*;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "community_join_requests")
public class CommunityJoinRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private long id;

    @Column(nullable = false)
    private UUID communityId;

    @Column(nullable = false)
    private UUID requestorId;

    @Column(nullable = false)
    private String message;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CommunityJoinRequestStatus status;
}
