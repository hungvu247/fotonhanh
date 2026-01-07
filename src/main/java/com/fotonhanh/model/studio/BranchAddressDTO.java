package com.fotonhanh.model.studio;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BranchAddressDTO {
    private String province;
    private String district;
    private String ward;
    private String addressLine;
}

