package com.fotonhanh.model.cms;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaqDto {
    private Long id;
    private String question;
    private String answer;
    private Boolean active;
    private Integer displayOrder;
}

