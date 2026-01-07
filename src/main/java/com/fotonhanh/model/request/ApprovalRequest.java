package com.fotonhanh.model.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApprovalRequest {
    @NotNull(message = "Trạng thái phê duyệt không được để trống")
    private String approvalStatus;

    @Size(max = 1000, message = "Lý do từ chối không được quá 1000 ký tự")
    private String rejectionReason;
}
