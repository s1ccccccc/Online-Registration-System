package com.onlineregistrationsystem.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AppointmentResponse(
    Long id,
    String appointmentNo,
    Long patientId,
    String patientName,
    Long departmentId,
    String departmentName,
    Long doctorId,
    String doctorName,
    String doctorTitle,
    Long scheduleSlotId,
    LocalDate visitDate,
    String period,
    String periodLabel,
    String status,
    String statusLabel,
    LocalDateTime createdAt,
    LocalDateTime cancelledAt,
    boolean cancellable
) {}
