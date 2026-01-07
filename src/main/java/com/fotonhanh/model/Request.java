package com.fotonhanh.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonSerialize(include = JsonSerialize.Inclusion.NON_NULL)
public class Request<T> implements Serializable {
    T dataRequest;
    PageRequest pageRequest;

    @Override
    public String toString() {
        return this.getDataRequest().getClass().toString() + this.getPageRequest().getPage() + this.getPageRequest().getSize();
    }
}
