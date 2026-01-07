package com.fotonhanh.model;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ProjectSearchRequest {
    private String title;
    private String description;
    private String location;
    private Long businessProfileId;
    private LocalDate projectDate;
    private int page = 0;
    private int size = 6;
}
