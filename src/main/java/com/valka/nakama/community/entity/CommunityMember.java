package com.valka.nakama.community.entity;

import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "community_members")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommunityMember {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "community_member_roles",
            joinColumns = @JoinColumn(name = "community_member_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Set<CommunityMemberRole> roles = new HashSet<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    @ManyToMany
    @JoinTable(
            name = "community_member_mappings",
            joinColumns = @JoinColumn(name = "community_member_id"),
            inverseJoinColumns = @JoinColumn(name = "community_id"),
            uniqueConstraints = {
                    @UniqueConstraint(
                            name = "uc_community_member",
                            columnNames = {"community_id", "community_member_id"}
                    )
            }
    )
    private List<Community> communities = new ArrayList<>();

    private CommunityMemberStatus mutedUntil;

    @Column(nullable = false)
    private LocalDateTime lastActiveAt;

    @PrePersist
    protected void onCreate() {
        this.joinedAt = LocalDateTime.now();
        this.lastActiveAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.lastActiveAt = LocalDateTime.now();
    }
}
