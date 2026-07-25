package com.valka.nakama.community.entity;

import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import org.springframework.cglib.core.Local;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "community_members")
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CommunityMember {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private CommunityMemberRole role;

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

    @Column(nullable = false)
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
