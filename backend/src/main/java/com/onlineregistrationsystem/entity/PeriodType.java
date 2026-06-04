package com.onlineregistrationsystem.entity;

public enum PeriodType {
    AM("上午"), PM("下午");

    private final String label;

    PeriodType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
