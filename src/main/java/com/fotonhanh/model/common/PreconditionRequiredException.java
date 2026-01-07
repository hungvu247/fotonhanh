package com.fotonhanh.model.common;

import java.util.ArrayList;
import java.util.List;

public class PreconditionRequiredException extends RuntimeException {
    private static final long serialVersionUID = -609099771903107222L;
    private List<Object> lstParam;

    public List<Object> getLstParam() {
        return this.lstParam;
    }

    public void setLstParam(List<Object> lstParam) {
        this.lstParam = lstParam;
    }

    public PreconditionRequiredException(String arg0) {
        super(arg0);
    }

    public PreconditionRequiredException(String arg0, Object... params) {
        super(arg0);
        this.lstParam = new ArrayList();

        for(Object object : params) {
            this.lstParam.add(object);
        }

    }
}

