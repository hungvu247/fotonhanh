package com.fotonhanh.model.cart;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CartDTO {
    private Long id;
    private List<ServicePackageCartDTO> servicePackages;
}
