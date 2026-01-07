package com.fotonhanh.model.news;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchNewsDto implements Serializable {

    private String keyword;
    private Long categoryId;
    private Boolean published;
    private Boolean featured;
    private String status;
    private Date fromDate;
    private Date toDate;
    private String author;
    private Long minViewCount;
    private String tag;
}