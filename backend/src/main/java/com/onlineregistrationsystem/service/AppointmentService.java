package com.onlineregistrationsystem.service;

import com.onlineregistrationsystem.dto.AppointmentCreateRequest;
import com.onlineregistrationsystem.dto.AppointmentResponse;
import com.onlineregistrationsystem.entity.*;
import com.onlineregistrationsystem.exception.ApiException;
import com.onlineregistrationsystem.mapper.AppointmentMapper;
import com.onlineregistrationsystem.mapper.CatalogMapper;
import com.onlineregistrationsystem.mapper.PatientMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AppointmentService {
    private static final Duration CANCEL_WINDOW = Duration.ofMinutes(30);

    private final AppointmentMapper appointmentMapper;
    private final PatientMapper patientMapper;
    private final CatalogMapper catalogMapper;

    public AppointmentService(AppointmentMapper appointmentMapper,
                              PatientMapper patientMapper,
                              CatalogMapper catalogMapper) {
        this.appointmentMapper = appointmentMapper;
        this.patientMapper = patientMapper;
        this.catalogMapper = catalogMapper;
    }

    @Transactional(readOnly = true)
    public List<AppointmentResponse> list(UserAccount user) {
        return appointmentMapper.findDetailsByUserId(user.getId());
    }

    @Transactional(readOnly = true)
    public AppointmentResponse detail(UserAccount user, Long id) {
        AppointmentResponse response = appointmentMapper.findDetailByIdAndUserId(id, user.getId());
        if (response == null) {
            throw ApiException.notFound("预约记录不存在");
        }
        return response;
    }

    @Transactional
    public AppointmentResponse create(UserAccount user, AppointmentCreateRequest request) {
        Patient patient = patientMapper.findByIdAndUserId(request.patientId(), user.getId());
        if (patient == null) {
            throw ApiException.badRequest("就诊人不存在或不属于当前账号");
        }

        ScheduleSlot slot = appointmentMapper.lockScheduleSlot(request.scheduleSlotId());
        if (slot == null) {
            throw ApiException.notFound("号源不存在");
        }

        if (slot.getWorkDate().isBefore(LocalDate.now().plusDays(1)) || slot.getWorkDate().isAfter(LocalDate.now().plusDays(7))) {
            throw ApiException.badRequest("只能预约未来7天内号源");
        }
        if (slot.getStatus() != ScheduleStatus.AVAILABLE || slot.getAvailableQuota() <= 0) {
            throw ApiException.conflict("当前号源不可预约");
        }

        Doctor doctor = catalogMapper.findDoctorById(slot.getDoctorId());
        if (doctor == null) {
            throw ApiException.notFound("医生不存在");
        }
        Department department = catalogMapper.findDepartmentById(doctor.getDepartmentId());
        if (department == null) {
            throw ApiException.notFound("科室不存在");
        }

        boolean duplicated = appointmentMapper.existsActiveDuplicate(patient.getId(), department.getId(), slot.getWorkDate());
        if (duplicated) {
            throw ApiException.conflict("同一就诊人同一科室同一天只能预约一次");
        }

        slot.setAvailableQuota(slot.getAvailableQuota() - 1);
        if (slot.getAvailableQuota() == 0) {
            slot.setStatus(ScheduleStatus.FULL);
        }
        appointmentMapper.updateScheduleSlot(slot);

        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(generateAppointmentNo());
        appointment.setUserId(user.getId());
        appointment.setPatientId(patient.getId());
        appointment.setDepartmentId(department.getId());
        appointment.setDoctorId(doctor.getId());
        appointment.setScheduleSlotId(slot.getId());
        appointment.setVisitDate(slot.getWorkDate());
        appointment.setPeriod(slot.getPeriod());
        appointment.setStatus(AppointmentStatus.PENDING);
        appointmentMapper.insert(appointment);

        return detail(user, appointment.getId());
    }

    @Transactional
    public AppointmentResponse cancel(UserAccount user, Long id) {
        Appointment appointment = appointmentMapper.findByIdAndUserId(id, user.getId());
        if (appointment == null) {
            throw ApiException.notFound("预约记录不存在");
        }
        if (appointment.getStatus() != AppointmentStatus.PENDING) {
            throw ApiException.badRequest("只有待就诊预约可以取消");
        }
        if (appointment.getCreatedAt().plus(CANCEL_WINDOW).isBefore(LocalDateTime.now())) {
            throw ApiException.forbidden("预约超过30分钟，不能取消");
        }

        ScheduleSlot slot = appointmentMapper.lockScheduleSlot(appointment.getScheduleSlotId());
        if (slot == null) {
            throw ApiException.notFound("号源不存在");
        }
        appointmentMapper.updateStatus(appointment.getId(), user.getId(), AppointmentStatus.CANCELLED, LocalDateTime.now());

        slot.setAvailableQuota(slot.getAvailableQuota() + 1);
        if (slot.getStatus() == ScheduleStatus.FULL && slot.getAvailableQuota() > 0) {
            slot.setStatus(ScheduleStatus.AVAILABLE);
        }
        appointmentMapper.updateScheduleSlot(slot);

        return detail(user, appointment.getId());
    }

    private String generateAppointmentNo() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 1000000);
        return "REG" + time + random;
    }
}
