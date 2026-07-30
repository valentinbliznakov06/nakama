package com.valka.nakama.community.entity;

import com.valka.nakama.community.enums.CommunityJoinRequestStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "community_join_requests")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommunityJoinRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "community_id")
    private Community community;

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
