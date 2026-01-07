package com.fotonhanh.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

//@Data
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
public interface LocationDTO {
    String getFullAddress();
    Boolean getIsPrimary();
}