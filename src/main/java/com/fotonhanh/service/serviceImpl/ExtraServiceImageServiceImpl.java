package com.fotonhanh.service.serviceImpl;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.ExtraServiceEntity;
import com.fotonhanh.entity.ExtraServiceImageEntity;
import com.fotonhanh.entity.UserEntity;
import com.fotonhanh.repository.BusinessProfileRepository;
import com.fotonhanh.repository.ExtraServiceImageRepository;
import com.fotonhanh.repository.ExtraServiceRepository;
import com.fotonhanh.repository.UserRepository;
import com.fotonhanh.service.ExtraServiceImageService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Transactional
public class ExtraServiceImageServiceImpl implements ExtraServiceImageService {

    private final Cloudinary cloudinary;
    private final ExtraServiceRepository extraServiceRepository;
    private final ExtraServiceImageRepository extraServiceImageRepository;


    private final UserRepository userRepository;
    private final BusinessProfileRepository businessProfileRepository;



    private BusinessProfileEntity getCurrentBusinessProfile() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalStateException("User is not authenticated.");
        }
        String principalName = auth.getName();

        UserEntity currentUser = userRepository.findByUsername(principalName)
                .or(() -> userRepository.findByEmail(principalName))
                .orElseThrow(() -> new RuntimeException("User không tồn tại: " + principalName));

        Long userId = currentUser.getId();
        return businessProfileRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy Business Profile cho user: " + principalName));
    }


    private void checkOwnership(ExtraServiceEntity extraService) {
        Long currentBusinessUserId = getCurrentBusinessProfile().getUserId();
        if (!extraService.getBusinessProfile().getUserId().equals(currentBusinessUserId)) {
            throw new AccessDeniedException("Bạn không có quyền thao tác với ảnh của dịch vụ này.");
        }
    }

    @Override
    public ExtraServiceImageEntity uploadImage(long extraServiceId, MultipartFile file, String caption) throws IOException {
        ExtraServiceEntity extraServiceEntity = extraServiceRepository.findById(extraServiceId)
                .orElseThrow(() -> new RuntimeException("Extra Service not found with id: " + extraServiceId));


        checkOwnership(extraServiceEntity);

        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "extra_services/" + extraServiceId));

        String imageUrl = uploadResult.get("secure_url").toString();

        ExtraServiceImageEntity image = ExtraServiceImageEntity.builder()
                .extraService(extraServiceEntity)
                .imageUrl(imageUrl)
                .caption(caption)
                .isPrimary(false)
                .build();

        return extraServiceImageRepository.save(image);
    }

    @Override
    public List<ExtraServiceImageEntity> uploadMultiple(long extraServiceId, List<MultipartFile> files, String caption) throws IOException {
        List<ExtraServiceImageEntity> results = new ArrayList<>();
        for (MultipartFile file : files) {
            ExtraServiceImageEntity uploaded = uploadImage(extraServiceId, file, caption);
            results.add(uploaded);
        }
        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExtraServiceImageEntity> getImages(Long extraServiceId) {
        return extraServiceImageRepository.findByExtraService_ExtraServiceId(extraServiceId);
    }

    @Override
    public ExtraServiceImageEntity setPrimaryImage(Integer imageId) throws IOException {
        ExtraServiceImageEntity image = extraServiceImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + imageId));

        checkOwnership(image.getExtraService());

        Long extraServiceId = image.getExtraService().getExtraServiceId();
        List<ExtraServiceImageEntity> allImages = extraServiceImageRepository.findByExtraService_ExtraServiceId(extraServiceId);

        for (ExtraServiceImageEntity img : allImages) {
            img.setIsPrimary(false);
        }

        image.setIsPrimary(true);

        extraServiceImageRepository.saveAll(allImages);
        return image;
    }

    @Override
    public void deleteImage(Integer imageId) throws IOException {
        ExtraServiceImageEntity image = extraServiceImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + imageId));

        checkOwnership(image.getExtraService());

        String publicId = extractPublicId(image.getImageUrl());
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());

        extraServiceImageRepository.delete(image);
    }

    private String extractPublicId(String imageUrl) {
        Pattern pattern = Pattern.compile("/upload/(?:v\\d+/)?([^\\.]+)");
        Matcher matcher = pattern.matcher(imageUrl);
        if (matcher.find()) {
            return matcher.group(1);
        }
        throw new RuntimeException("Could not extract public_id from URL: " + imageUrl);
    }
}