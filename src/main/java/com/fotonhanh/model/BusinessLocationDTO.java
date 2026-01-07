package com.fotonhanh.model;

import com.fotonhanh.entity.BusinessProfileEntity;
import com.fotonhanh.entity.UserEntity;
import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.LastModifiedDate;

import java.util.Date;

@Data
public class BusinessLocationDTO {


    // Fields for address and phone
    private String phone;
    private String province;
    private String district;
    private String ward;
    private String addressLine;
    private Boolean primaryAddress = false;
    private Boolean isUser;
    // Fields cho việc liên kết - Chỉ cần 1 trong 2 là đủ
    private Long userId;
    private Long businessProfileId;

}
