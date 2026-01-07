package com.fotonhanh.service.serviceImpl;

import com.cloudinary.Cloudinary;
import com.fotonhanh.constant.FileType;
import com.fotonhanh.entity.ApplicationFileEntity;
import com.fotonhanh.entity.VerificationApplicationEntity;
import com.fotonhanh.repository.ApplicationFileRepository;
import com.fotonhanh.service.BusinessProfileDocumentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class BusinessProfileDocumentServiceImpl implements BusinessProfileDocumentService {
    private final Cloudinary cloudinary;
    private final ApplicationFileRepository applicationFileRepository;

    @Transactional
    public List<ApplicationFileEntity> uploadFiles(
            VerificationApplicationEntity application,
            List<MultipartFile> files
    ) throws IOException {

        if (files == null || files.isEmpty()) {
            return List.of();
        }

        List<ApplicationFileEntity> savedFiles = new ArrayList<>();

        for (MultipartFile file : files) {

            if (file.isEmpty()) continue;

            String contentType = file.getContentType();
            boolean isPdf = "application/pdf".equalsIgnoreCase(contentType);

            Map<String, Object> params = new HashMap<>();
            params.put("folder", "applications/" + application.getUser().getId());

            if (isPdf) {
                // ===== PDF =====
                params.put("resource_type", "raw");

                String originalName = file.getOriginalFilename();
                String fileNameNoExt = originalName.substring(0, originalName.lastIndexOf('.'));

                params.put("public_id", fileNameNoExt);
                params.put("format", "pdf");

            } else {
                // ===== IMAGE =====
                params.put("resource_type", "image");
            }

            Map<?, ?> uploadResult = cloudinary.uploader()
                    .upload(file.getBytes(), params);

            String url = uploadResult.get("secure_url").toString();

            ApplicationFileEntity entity = ApplicationFileEntity.builder()
                    .application(application)
                    .fileUrl(url)
                    .originalName(file.getOriginalFilename())
                    .contentType(contentType)
                    .fileSize(file.getSize())
                    .fileType(isPdf ? FileType.PDF : FileType.IMAGE)
                    .build();

            applicationFileRepository.save(entity);
            savedFiles.add(entity);
        }

        return savedFiles;
    }


}
