package com.onlineregistrationsystem.controller;

import com.onlineregistrationsystem.dto.PatientRequest;
import com.onlineregistrationsystem.dto.PatientResponse;
import com.onlineregistrationsystem.entity.UserAccount;
import com.onlineregistrationsystem.service.AuthService;
import com.onlineregistrationsystem.service.PatientService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {
    private final PatientService patientService;
    private final AuthService authService;

    public PatientController(PatientService patientService, AuthService authService) {
        this.patientService = patientService;
        this.authService = authService;
    }

    @GetMapping
    public List<PatientResponse> list(HttpServletRequest request) {
        UserAccount user = authService.requireUser(request);
        return patientService.list(user);
    }

    @PostMapping
    public PatientResponse create(HttpServletRequest request, @Valid @RequestBody PatientRequest body) {
        UserAccount user = authService.requireUser(request);
        return patientService.create(user, body);
    }
}
