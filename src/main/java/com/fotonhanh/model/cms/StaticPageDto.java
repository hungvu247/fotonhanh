package com.fotonhanh.model.cms;

import com.fotonhanh.constant.StaticPageType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaticPageDto {
    private StaticPageType type;
    private String title;
    private String content;
}

