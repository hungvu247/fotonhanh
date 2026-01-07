package com.fotonhanh.service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.fotonhanh.entity.ServicePackageEntity;
import com.fotonhanh.entity.ServicePackageImageEntity;
import com.fotonhanh.repository.ServicePackageImageRepository;
import com.fotonhanh.repository.ServicePackageRepository; // Giả sử bạn đã có repo này
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ServicePackageImageService {

    private final Cloudinary cloudinary;
    private final ServicePackageRepository servicePackageRepository;
    private final ServicePackageImageRepository servicePackageImageRepository;

    public ServicePackageImageEntity uploadImage(long packageId, MultipartFile file, String caption) throws IOException {
        ServicePackageEntity servicePackageEntity = servicePackageRepository.findById(packageId)
                .orElseThrow(() -> new RuntimeException("Service Package not found with id: " + packageId));


        Map<?, ?> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap("folder", "service_packages/" + packageId));

        String imageUrl = uploadResult.get("secure_url").toString();

        ServicePackageImageEntity image = ServicePackageImageEntity.builder()
                .servicePackage(servicePackageEntity)
                .imageUrl(imageUrl)
                .caption(caption)
                .isPrimary(false)
                .build();

        return servicePackageImageRepository.save(image);
    }

    public List<ServicePackageImageEntity> uploadMultiple(long packageId, List<MultipartFile> files, String caption) throws IOException {
        List<ServicePackageImageEntity> results = new ArrayList<>();
        for (MultipartFile file : files) {
            ServicePackageImageEntity uploaded = uploadImage(packageId, file, caption);
            results.add(uploaded);
        }
        return results;
    }

    public List<ServicePackageImageEntity> getImages(Long packageId) {
        return servicePackageImageRepository.findByServicePackage_PackageId(packageId);
    }

    public ServicePackageImageEntity setPrimaryImage(Integer imageId) {
        ServicePackageImageEntity image = servicePackageImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + imageId));

        Long packageId = image.getServicePackage().getPackageId();
        List<ServicePackageImageEntity> allImages = servicePackageImageRepository.findByServicePackage_PackageId(packageId);


        for (ServicePackageImageEntity img : allImages) {
            img.setIsPrimary(false);
        }


        image.setIsPrimary(true);

        servicePackageImageRepository.saveAll(allImages);
        return image;
    }

    public void deleteImage(Integer imageId) throws IOException {
        ServicePackageImageEntity image = servicePackageImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found with id: " + imageId));


        String publicId = extractPublicId(image.getImageUrl());
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());


        servicePackageImageRepository.delete(image);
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