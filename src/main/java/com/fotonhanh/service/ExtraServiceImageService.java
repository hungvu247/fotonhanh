package com.fotonhanh.service;
import com.fotonhanh.entity.ExtraServiceImageEntity;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

public interface ExtraServiceImageService {
    ExtraServiceImageEntity uploadImage(long extraServiceId, MultipartFile file, String caption) throws IOException;

    List<ExtraServiceImageEntity> uploadMultiple(long extraServiceId, List<MultipartFile> files, String caption) throws IOException;

    List<ExtraServiceImageEntity> getImages(Long extraServiceId);

    ExtraServiceImageEntity setPrimaryImage(Integer imageId) throws IOException;

    void deleteImage(Integer imageId) throws IOException;
}
