package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.dto.CreateCommunityRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityMemberStatus;
import com.valka.nakama.community.enums.CommunityVisibility;
import com.valka.nakama.community.repository.CommunityRepository;
import com.valka.nakama.community.service.CommunityMembershipService;
import com.valka.nakama.community.util.ImageUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@Service
public class CommunityServiceImpl {
    private final CommunityRepository communityRepository;
    private final CommunityMembershipService communityMembershipService;
    private final TransactionTemplate transactionTemplate;

    @Transactional
    public Community createCommunity(CreateCommunityRequestDTO dto, UUID userId) {
        if(communityRepository.findByName(dto.getName())){
            throw new IllegalArgumentException("Community with name " + dto.getName() + " already exists");
        }

        Community savedCommunity = communityRepository.save(Community
                .builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .visibility(dto.getVisibility() == null ? CommunityVisibility.PUBLIC : dto.getVisibility())
                .joinPolicy(dto.getJoinPolicy() == null ? CommunityJoinPolicy.OPEN : dto.getJoinPolicy())
                .build()
        );

        savedCommunity.setImageUrl(savedCommunity.getId().toString());
        communityRepository.save(savedCommunity);

        CommunityMembership savedCommunityMembership = communityMembershipService.save(CommunityMembership
                .builder()
                .userId(userId)
                .community(savedCommunity)
                .status(CommunityMemberStatus.ACTIVE)
                .role(CommunityMemberRole.ADMIN)
                .build()
        );

        final UUID communityId = savedCommunity.getId();
        final UUID membershipId = savedCommunityMembership.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                CompletableFuture.runAsync(() -> saveImage(dto.getImage(), communityId))
                        .exceptionally(ex -> {
                            transactionTemplate.execute(status -> {
                                communityMembershipService.deleteById(membershipId);
                                communityRepository.deleteById(communityId);
                                return null;
                            });
                            return null;
                        });
            }
        });

        return savedCommunity;
    }

    private void saveImage(MultipartFile image, UUID communityId) {
        if(image != null){
            Path uploadRootDir = ImageUtil.getUploadRootDirectory();

            Path communityImageDir = ImageUtil.getCommunityImageDirectory(uploadRootDir, communityId);

            ImageUtil.deleteExistingImages(communityImageDir);

            Path communityPfpPath = ImageUtil.resolveProfilePicturePath(
                    image,
                    communityImageDir,
                    communityId
            );

            ImageUtil.saveProfilePicture(image, communityPfpPath);
        }
    }
}
