package com.fotonhanh.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.BusinessProfileImageEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.repository.BusinessProfileImageRepository;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.util.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BussinessProfileImageService {

    private final Cloudinary cloudinary;
    private final BusinessProfileRepository businessProfileRepository;
    private final BusinessProfileImageRepository businessProfileImageRepository;
private final UserRepository userRepository;
    // Upload & Save
    private final JwtUtil jwtUtil;
    @Transactional
    public BusinessProfileImageEntity uploadImage(
            Long businessProfileId,
            MultipartFile file,
            String caption,
            Boolean isPrimary
    ) throws IOException {

        if (file.isEmpty()) {
            throw new IllegalArgumentException("Cannot upload empty file");
        }

        BusinessProfileEntity businessProfile;

        if (businessProfileId != null) {
            // 1. Nếu đã có ID business profile -> lấy ra luôn
            businessProfile = businessProfileRepository.findById(businessProfileId)
                    .orElseThrow(() -> new RuntimeException("BusinessProfile not found with id " + businessProfileId));

        } else {
            // 2. Nếu chưa có businessProfileId thì auto tạo theo userId

            UserEntity currentUser = userRepository.findById(businessProfileId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // tìm xem user đó có BP chưa
            businessProfile = businessProfileRepository.findById(currentUser.getId())
                    .orElseGet(() -> {
                        BusinessProfileEntity bp = new BusinessProfileEntity();
                        bp.setUser(currentUser);
                        return businessProfileRepository.save(bp);
                    });
        }


        // 3. Upload Cloudinary
        Map params = ObjectUtils.asMap(
                "folder", "studios/" + businessProfile.getUser().getId(),
                "resource_type", "image"
        );

        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(), params);
        String imageUrl = uploadResult.get("secure_url").toString();

        if ("avatar".equalsIgnoreCase(caption) || Boolean.TRUE.equals(isPrimary)) {
            handleExistingAvatarsOrCoverImages(businessProfile.getUserId(),caption);
        }
        if ("cover".equalsIgnoreCase(caption) || Boolean.TRUE.equals(isPrimary)) {
            handleExistingAvatarsOrCoverImages(businessProfile.getUserId(),caption);
        }
        BusinessProfileImageEntity image = BusinessProfileImageEntity.builder()
                .businessProfile(businessProfile)
                .imageUrl(imageUrl)
                .caption(caption)
                .isPrimary(isPrimary)
                .build();

        return businessProfileImageRepository.save(image);
    }

    // Helper method to keep the main logic clean
    private void handleExistingAvatarsOrCoverImages(long studioId,String caption) {
        // Use the optimized repository method
        List<BusinessProfileImageEntity> oldAvatars = businessProfileImageRepository
                .findByBusinessProfile_UserIdAndCaption(studioId, caption);

        if (!oldAvatars.isEmpty()) {
            for (BusinessProfileImageEntity oldAvatar : oldAvatars) {
                oldAvatar.setCaption("");
                oldAvatar.setIsPrimary(false);
            }
            // Save changes to DB
            businessProfileImageRepository.saveAll(oldAvatars);
        }
    }
    public List<BusinessProfileImageEntity> uploadMultiple(String token, List<MultipartFile> files, String caption,Boolean isPrimary) throws IOException {
        List<BusinessProfileImageEntity> results = new ArrayList<>();
        String username=jwtUtil.getUsernameFromToken(token);
        UserEntity user =userRepository.getFirstByUsername(username);
        for (MultipartFile file : files) {
            BusinessProfileImageEntity uploaded = uploadImage(user.getId(), file, caption,isPrimary);
            results.add(uploaded);
        }
        return results;
    }
    // Lấy gallery theo studio
    public List<BusinessProfileImageEntity> getImages(Long studioId) {
        return businessProfileImageRepository.findByBusinessProfile_UserId(studioId);
    }

    // Set ảnh chính
    public BusinessProfileImageEntity setPrimaryImage(Integer imageId) {
        BusinessProfileImageEntity image = businessProfileImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        // reset ảnh khác về false
        List<BusinessProfileImageEntity> images = businessProfileImageRepository.findByBusinessProfile_UserId(image.getBusinessProfile().getUserId());
        for (BusinessProfileImageEntity img : images) {
            img.setIsPrimary(false);
        }
        image.setIsPrimary(true);

        businessProfileImageRepository.saveAll(images);
        return image;
    }

    // Update caption
    public BusinessProfileImageEntity updateCaption(Integer imageId, String caption) {
        BusinessProfileImageEntity image = businessProfileImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));
        image.setCaption(caption);
        return businessProfileImageRepository.save(image);
    }

    // Delete (Cloudinary + DB)
    public void deleteImage(Integer imageId) throws IOException {
        BusinessProfileImageEntity image = businessProfileImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        // Xóa trên Cloudinary
        cloudinary.uploader().destroy(extractPublicId(image.getImageUrl()), ObjectUtils.emptyMap());

        // Xóa DB
        businessProfileImageRepository.delete(image);
    }

    // Hàm phụ để lấy public_id từ URL Cloudinary
    private String extractPublicId(String imageUrl) {
        // VD: https://res.cloudinary.com/ds77ah1c/image/upload/v1699999999/studios/123/abc123.jpg
        // => public_id = studios/123/abc123
        String[] parts = imageUrl.split("/");
        String filename = parts[parts.length - 1];
        String folder = parts[parts.length - 2];
        return folder + "/" + filename.substring(0, filename.lastIndexOf("."));
    }
}
