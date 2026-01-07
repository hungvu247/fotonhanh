package com.fotonhanh.model;
import lombok.Getter;
import lombok.Setter;
import java.util.ArrayList;
import java.util.List;
@Getter
@Setter

public class ExtraServiceDTO {
    private Long extraServiceId;
    private String name;
    private String description;
    private Long price;
    private Boolean active = true;
    private List<ExtraServiceImageDto> images = new ArrayList<>();

}
