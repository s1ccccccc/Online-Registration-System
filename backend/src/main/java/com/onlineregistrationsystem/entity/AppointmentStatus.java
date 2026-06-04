package com.onlineregistrationsystem.entity;

public enum AppointmentStatus {
    PENDING("待就诊"), CANCELLED("已取消"), COMPLETED("已完成");

    private final String label;

    AppointmentStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
