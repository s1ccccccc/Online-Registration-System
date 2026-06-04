package com.onlineregistrationsystem.entity;

public enum ScheduleStatus {
    AVAILABLE("可预约"), FULL("已约满"), SUSPENDED("停诊");

    private final String label;

    ScheduleStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
