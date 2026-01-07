package com.fotonhanh.model.admin;

import lombok.*;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionForAdminDto {

    private Long transactionId;
    private Double amount;
    private Integer status;
    private Integer typeOfTransaction;
    private Integer paymentMethod; // 🔹 1=VNPay, 2=Momo, 3=Thẻ ngân hàng

    private String createdBy;
    private Date createdAt;

    // 🔹 Bổ sung thêm để FE hiển thị
    private Long bookingId;
    private String customerName;
    private String businessProfileName;
}