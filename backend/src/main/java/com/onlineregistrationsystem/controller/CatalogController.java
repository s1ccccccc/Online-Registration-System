package com.onlineregistrationsystem.controller;

import com.onlineregistrationsystem.dto.DepartmentResponse;
import com.onlineregistrationsystem.dto.DoctorResponse;
import com.onlineregistrationsystem.dto.ScheduleSlotResponse;
import com.onlineregistrationsystem.service.CatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/departments")
    public List<DepartmentResponse> departments() {
        return catalogService.departments();
    }

    @GetMapping("/departments/{departmentId}/doctors")
    public List<DoctorResponse> doctors(@PathVariable Long departmentId) {
        return catalogService.doctors(departmentId);
    }

    @GetMapping("/doctors/{doctorId}/schedules")
    public List<ScheduleSlotResponse> schedules(@PathVariable Long doctorId) {
        return catalogService.schedules(doctorId);
    }
}
