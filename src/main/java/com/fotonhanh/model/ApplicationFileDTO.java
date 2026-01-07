package com.fotonhanh.model;

import com.fotonhanh.constant.FileType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApplicationFileDTO {
    private Long id;
    private String fileUrl;
    private String originalName;
    private FileType fileType;
    private Long fileSize;
}
