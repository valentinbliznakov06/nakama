package com.valka.nakama.community.service.impl;

import com.valka.nakama.community.dto.CreateCommunityRequestDTO;
import com.valka.nakama.community.entity.Community;
import com.valka.nakama.community.entity.CommunityMember;
import com.valka.nakama.community.enums.CommunityJoinPolicy;
import com.valka.nakama.community.enums.CommunityMemberRole;
import com.valka.nakama.community.enums.CommunityVisibility;
import com.valka.nakama.community.repository.CommunityRepository;
import com.valka.nakama.community.service.CommunityMemberService;
import com.valka.nakama.community.util.ImageUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class CommunityServiceImpl {
    private final CommunityRepository communityRepository;
    private CommunityMemberService communityMemberService;

    @Transactional
    public Community createCommunity(CreateCommunityRequestDTO dto, UUID userId) {
        if(communityRepository.findByName(dto.getName())){
            throw new IllegalArgumentException("Community with name " + dto.getName() + " already exists");
        }

        CommunityMember member = communityMemberService.findByUserId(userId);
        if(member == null){
            member = communityMemberService.createMember(userId);
        }

        Community savedCommunity = communityRepository.save(Community.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .visibility(dto.getVisibility() == null ? CommunityVisibility.PUBLIC : dto.getVisibility())
                .joinPolicy(dto.getJoinPolicy() == null ? CommunityJoinPolicy.OPEN : dto.getJoinPolicy())
                .build()
        );

        member.getCommunities().add(savedCommunity);
        communityMemberService.save(member);

        return savedCommunity;
    }

    private void saveImage(MultipartFile image, UUID communityId) {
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
