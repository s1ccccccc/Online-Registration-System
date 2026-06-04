package com.onlineregistrationsystem.dto;

import java.time.LocalDate;

public record ScheduleSlotResponse(
    Long id,
    Long doctorId,
    LocalDate workDate,
    String period,
    String periodLabel,
    Integer totalQuota,
    Integer availableQuota,
    String status,
    String statusLabel
) {}
