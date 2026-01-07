package com.fotonhanh.model.schedule;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;

public interface SlotResponse {
    Long getSlotId();
    Long getScheduleId();
    int getDayOfWeek();
    LocalTime getSlotStartTime();
    LocalTime getSlotEndTime();

    Integer getIsAvailable();  // 0/1: Availability sau adjust role (PHOTOGRAPHER disable nếu overlap)

    // Thêm mới: 0/1 - Có booking CONFIRMED overlap không (độc lập role, để FE UI warning cho STUDIO)
    Integer getHasBooking();   // 1 nếu EXISTS overlap, 0 nếu không

    Long getServicePackageId();
    Long getProviderId();      // userId của photographer/studio
    String getRole();          // Role của owner để FE biết (PHOTOGRAPHER/STUDIO)
    Date getCreatedAt();
}