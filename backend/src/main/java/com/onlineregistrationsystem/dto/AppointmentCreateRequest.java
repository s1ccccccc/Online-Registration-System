package com.onlineregistrationsystem.dto;

import jakarta.validation.constraints.NotNull;

public record AppointmentCreateRequest(
    @NotNull(message = "就诊人不能为空") Long patientId,
    @NotNull(message = "号源不能为空") Long scheduleSlotId
) {}
