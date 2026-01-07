package com.fotonhanh.model.customrequest;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApproveRequestDto {
    private Long quoteId;      // Quote được chọn để approve
    private Long typeId;       // Tùy chọn: loại dịch vụ để tạo service package (nếu không truyền sẽ tự chọn)
    private String serviceName; // Tùy chọn: tên service package sẽ tạo
}