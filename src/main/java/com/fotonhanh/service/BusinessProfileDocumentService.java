package com.fotonhanh.service;

import com.fotonhanh.entity.ApplicationFileEntity;
import com.fotonhanh.entity.VerificationApplicationEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

public interface BusinessProfileDocumentService {
    List<ApplicationFileEntity> uploadFiles(
            VerificationApplicationEntity application,
            List<MultipartFile> files)throws IOException;
}
