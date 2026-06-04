package com.onlineregistrationsystem.service;

import com.onlineregistrationsystem.dto.DepartmentResponse;
import com.onlineregistrationsystem.dto.DoctorResponse;
import com.onlineregistrationsystem.dto.ScheduleSlotResponse;
import com.onlineregistrationsystem.entity.Department;
import com.onlineregistrationsystem.entity.Doctor;
import com.onlineregistrationsystem.entity.ScheduleSlot;
import com.onlineregistrationsystem.exception.ApiException;
import com.onlineregistrationsystem.mapper.CatalogMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CatalogService {
    private final CatalogMapper catalogMapper;

    public CatalogService(CatalogMapper catalogMapper) {
        this.catalogMapper = catalogMapper;
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> departments() {
        return catalogMapper.findDepartments().stream().map(this::toDepartment).toList();
    }

    @Transactional(readOnly = true)
    public List<DoctorResponse> doctors(Long departmentId) {
        if (!catalogMapper.departmentExists(departmentId)) {
            throw ApiException.notFound("科室不存在");
        }
        return catalogMapper.findDoctorsByDepartmentId(departmentId).stream().map(this::toDoctor).toList();
    }

    @Transactional(readOnly = true)
    public List<ScheduleSlotResponse> schedules(Long doctorId) {
        if (!catalogMapper.doctorExists(doctorId)) {
            throw ApiException.notFound("医生不存在");
        }
        LocalDate start = LocalDate.now().plusDays(1);
        LocalDate end = LocalDate.now().plusDays(7);
        return catalogMapper.findDoctorSlots(doctorId, start, end).stream().map(this::toSchedule).toList();
    }

    private DepartmentResponse toDepartment(Department department) {
        return new DepartmentResponse(department.getId(), department.getName(), department.getDescription());
    }

    private DoctorResponse toDoctor(Doctor doctor) {
        return new DoctorResponse(
            doctor.getId(),
            doctor.getDepartmentId(),
            doctor.getName(),
            doctor.getTitle(),
            doctor.getSpecialty(),
            doctor.getProfile()
        );
    }

    private ScheduleSlotResponse toSchedule(ScheduleSlot slot) {
        return new ScheduleSlotResponse(
            slot.getId(),
            slot.getDoctorId(),
            slot.getWorkDate(),
            slot.getPeriod().name(),
            slot.getPeriod().getLabel(),
            slot.getTotalQuota(),
            slot.getAvailableQuota(),
            slot.getStatus().name(),
            slot.getStatus().getLabel()
        );
    }
}
