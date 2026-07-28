package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.dto.CommunityDTO;
import com.valka.nakama.community.dto.CreateCommunityRequestDTO;
import com.valka.nakama.community.dto.GetMyCommunityRequestDTO;
import com.valka.nakama.community.dto.UpdateCommunityRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMembership;
import com.valka.nakama.community.enums.*;
import com.valka.nakama.community.repository.CommunityRepository;
import com.valka.nakama.community.service.CommunityMembershipService;
import com.valka.nakama.community.service.CommunityService;
import com.valka.nakama.community.util.ImageUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RequiredArgsConstructor
@Service
public class CommunityServiceImpl implements CommunityService {
    private final CommunityRepository communityRepository;
    private final CommunityMembershipService communityMembershipService;
    private final TransactionTemplate transactionTemplate;
    private final TaskExecutor taskExecutor;

    @Transactional
    @Override
    public Community createCommunity(CreateCommunityRequestDTO dto, UUID userId) {

        final byte[] imageBytes;
        final String originalFilename;
        final String contentType;
        try {
            if (dto.getImage() != null && !dto.getImage().isEmpty()) {
                imageBytes = dto.getImage().getBytes();
                originalFilename = dto.getImage().getOriginalFilename();
                contentType = dto.getImage().getContentType();
            } else {
                imageBytes = null;
                originalFilename = null;
                contentType = null;
            }
        } catch (IOException e) {
            throw new RuntimeException("Error occurred reading the shit", e);
        }

        if(communityRepository.existsByName(dto.getName())){
            throw new IllegalArgumentException("Community with name " + dto.getName() + " already exists");
        }

        Community savedCommunity = communityRepository.save(Community
                .builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .visibility(dto.getVisibility() == null ? CommunityVisibility.PUBLIC : dto.getVisibility())
                .joinPolicy(dto.getJoinPolicy() == null ? CommunityJoinPolicy.OPEN : dto.getJoinPolicy())
                .status(CommunityStatus.ACTIVE)
                .ownerId(userId)
                .build()
        );

        savedCommunity.setImageUrl(savedCommunity.getId().toString());

        CommunityMembership savedCommunityMembership = communityMembershipService.save(CommunityMembership
                .builder()
                .userId(userId)
                .community(savedCommunity)
                .status(CommunityMemberStatus.ACTIVE)
                .role(CommunityMemberRole.OWNER)
                .build()
        );

        setImage(savedCommunity, savedCommunityMembership, imageBytes, originalFilename, contentType);

        return savedCommunity;
    }

    private void setImage(Community savedCommunity, CommunityMembership savedCommunityMembership, byte[] imageBytes, String originalFilename, String contentType) {
        final UUID communityId = savedCommunity.getId();
        final UUID membershipId = savedCommunityMembership.getId();
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                if (imageBytes != null) {
                    CompletableFuture.runAsync(() -> saveImage(imageBytes, originalFilename, contentType, communityId), taskExecutor)
                            .exceptionally(ex -> {
                                transactionTemplate.execute(status -> {
                                    communityMembershipService.deleteById(membershipId);
                                    communityRepository.deleteById(communityId);
                                    return null;
                                });
                                return null;
                            });
                }
            }
        });
    }

    private void saveImage(byte[] imageBytes, String originalFilename, String contentType, UUID communityId) {
        if(imageBytes != null){
            Path uploadRootDir = ImageUtil.getUploadRootDirectory();

            Path communityImageDir = ImageUtil.getCommunityImageDirectory(uploadRootDir, communityId);

            ImageUtil.deleteExistingImages(communityImageDir);

            Path communityPfpPath = ImageUtil.resolveProfilePicturePath(
                    originalFilename,
                    contentType,
                    communityImageDir,
                    communityId
            );

            ImageUtil.saveProfilePicture(imageBytes, communityPfpPath);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public Community getCommunityById(UUID communityId) {
        return communityRepository.findById(communityId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Community with id " + communityId + " not found"
                        )
                );
    }

    @Transactional(readOnly = true)
    @Override
    public GetMyCommunityRequestDTO getMyCommunities(UUID ownerId, Pageable pageable){
        Page<Community> communityPage = communityRepository.findByOwnerId(ownerId, pageable);
        if(communityPage == null){
            throw new IllegalArgumentException("Nothing here ig");
        }

        List<CommunityDTO> myCommunities = communityPage
                .map(c -> CommunityDTO
                        .builder()
                        .id(c.getId())
                        .imageUrl(c.getImageUrl())
                        .status(c.getStatus())
                        .visibility(c.getVisibility())
                        .joinPolicy(c.getJoinPolicy())
                        .ownerId(c.getOwnerId())
                        .description(c.getDescription())
                        .build()
                ).toList();

        return new GetMyCommunityRequestDTO(communityPage, myCommunities);
    }

    @Transactional
    @Override
    public Community updateCommunity(UUID userId, UUID communityId, UpdateCommunityRequestDTO dto) {
        Community community = communityRepository.findById(communityId)
                .orElseThrow(() -> new IllegalArgumentException("No community ig"));

        if (!community.getOwnerId().equals(userId)) {
            throw new IllegalStateException("You do not have permission bro");
        }

        final byte[] imageBytes;
        final String originalFilename;
        final String contentType;
        try {
            if (dto.getImage() != null && !dto.getImage().isEmpty()) {
                imageBytes = dto.getImage().get().getBytes();
                originalFilename = dto.getImage().get().getOriginalFilename();
                contentType = dto.getImage().get().getContentType();
            } else {
                imageBytes = null;
                originalFilename = null;
                contentType = null;
            }
        } catch (IOException e) {
            throw new RuntimeException("Error occurred reading the shit", e);
        }

        if (dto.getName() != null) dto.getName().ifPresent(community::setName);
        if (dto.getDescription() != null) dto.getDescription().ifPresent(community::setDescription);
        if (dto.getVisibility() != null) dto.getVisibility().ifPresent(community::setVisibility);
        if (dto.getJoinPolicy() != null) dto.getJoinPolicy().ifPresent(community::setJoinPolicy);
        if (dto.getStatus() != null) dto.getStatus().ifPresent(community::setStatus);
        if (dto.getOwnerId() != null) dto.getOwnerId().ifPresent(community::setOwnerId);

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                if (imageBytes != null) {
                    CompletableFuture.runAsync(() -> saveImage(imageBytes, originalFilename, contentType, community.getId()), taskExecutor)
                            .exceptionally(ex -> {
                                transactionTemplate.execute(status -> {
                                    Community threadCommunity = communityRepository.findById(community.getId()).orElseThrow(() -> new IllegalArgumentException("No community ig"));
                                    threadCommunity.setImageUrl(null);
                                    return null;
                                });
                                return null;
                            });
                }
            }
        });

        return community;
    }

    @Override
    public Community findById(UUID communityId) {
        return communityRepository.findById(communityId).orElseThrow(() -> new RuntimeException("no communtty ig"));
    }
}
