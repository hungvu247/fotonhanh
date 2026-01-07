package com.fotonhanh.model;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class PageRequest implements Serializable {
    int page;
    int size;
}
