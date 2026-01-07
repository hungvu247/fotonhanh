package com.fotonhanh.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ApplicationRequestDTO {
    @NotBlank(message = "Họ tên không được để trống")
    @Size(max = 150, message = "Họ tên tối đa 150 ký tự")
    private String fullName;

    @NotBlank(message = "Số điện thoại không được để trống")
    @Pattern(regexp = "^[+]?[0-9 .()-]{8,25}$", message = "Số điện thoại không hợp lệ")
    private String phoneNumber;

    @Size(max = 500, message = "Liên kết portfolio tối đa 500 ký tự")
    private String portfolioUrl;

    @Size(max = 2000, message = "Giới thiệu tối đa 2000 ký tự")
    private String bio;

    // Location fields from client form
    private String province;   // Tỉnh/Thành
    private String district;   // Quận/Huyện
    private String ward;       // Phường/Xã
    private String address;    // Địa chỉ chi tiết
}
