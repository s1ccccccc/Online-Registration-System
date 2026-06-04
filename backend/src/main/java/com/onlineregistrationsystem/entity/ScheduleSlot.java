package com.onlineregistrationsystem.entity;

import java.time.LocalDate;

public class ScheduleSlot {
    private Long id;
    private Long doctorId;
    private LocalDate workDate;
    private PeriodType period;
    private Integer totalQuota;
    private Integer availableQuota;
    private ScheduleStatus status;
    private Long version;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public LocalDate getWorkDate() { return workDate; }
    public void setWorkDate(LocalDate workDate) { this.workDate = workDate; }
    public PeriodType getPeriod() { return period; }
    public void setPeriod(PeriodType period) { this.period = period; }
    public Integer getTotalQuota() { return totalQuota; }
    public void setTotalQuota(Integer totalQuota) { this.totalQuota = totalQuota; }
    public Integer getAvailableQuota() { return availableQuota; }
    public void setAvailableQuota(Integer availableQuota) { this.availableQuota = availableQuota; }
    public ScheduleStatus getStatus() { return status; }
    public void setStatus(ScheduleStatus status) { this.status = status; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}
