package com.fotonhanh.model.common;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConflictException extends RuntimeException {

        private static final long serialVersionUID = -609099771903107222L;
        private List<Object> lstParam = new ArrayList<>();

        public ConflictException(String message) {
            super(message);
        }

        public ConflictException(String message, Object... params) {
            super(message);
            if (params != null) {
                this.lstParam.addAll(Arrays.asList(params));
            }
        }

        public List<Object> getLstParam() {
            return lstParam;
        }

        public void setLstParam(List<Object> lstParam) {
            this.lstParam = lstParam;
        }
}