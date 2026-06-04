package com.onlineregistrationsystem.service;

import com.onlineregistrationsystem.dto.PatientRequest;
import com.onlineregistrationsystem.dto.PatientResponse;
import com.onlineregistrationsystem.entity.Patient;
import com.onlineregistrationsystem.entity.UserAccount;
import com.onlineregistrationsystem.mapper.PatientMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PatientService {
    private final PatientMapper patientMapper;

    public PatientService(PatientMapper patientMapper) {
        this.patientMapper = patientMapper;
    }

    @Transactional(readOnly = true)
    public List<PatientResponse> list(UserAccount user) {
        return patientMapper.findByUserId(user.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional
    public PatientResponse create(UserAccount user, PatientRequest request) {
        Patient patient = new Patient();
        patient.setUserId(user.getId());
        patient.setName(request.name().trim());
        patient.setIdCardNo(request.idCardNo().trim().toUpperCase());
        patient.setPhone(request.phone().trim());
        patientMapper.insert(patient);
        return toResponse(patient);
    }

    private PatientResponse toResponse(Patient patient) {
        return new PatientResponse(patient.getId(), patient.getName(), patient.getIdCardNo(), patient.getPhone());
    }
}
