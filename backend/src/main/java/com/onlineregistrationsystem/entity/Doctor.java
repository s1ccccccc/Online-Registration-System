package com.onlineregistrationsystem.entity;

public class Doctor {
    private Long id;
    private Long departmentId;
    private String name;
    private String title;
    private String specialty;
    private String profile;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getProfile() { return profile; }
    public void setProfile(String profile) { this.profile = profile; }
}
