package com.fotonhanh.model.schedule;

public interface ScheduleProjection {
    Long getId();
    java.util.Date getStartDateTime();
    java.util.Date getEndDateTime();
    Integer getAvailableStatus();
    java.util.Date getCreatedAt();
    java.util.Date getUpdatedAt();
}
