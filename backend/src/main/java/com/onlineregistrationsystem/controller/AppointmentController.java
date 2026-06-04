package com.onlineregistrationsystem.controller;

import com.onlineregistrationsystem.dto.AppointmentCreateRequest;
import com.onlineregistrationsystem.dto.AppointmentResponse;
import com.onlineregistrationsystem.entity.UserAccount;
import com.onlineregistrationsystem.service.AppointmentService;
import com.onlineregistrationsystem.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private final AppointmentService appointmentService;
    private final AuthService authService;

    public AppointmentController(AppointmentService appointmentService, AuthService authService) {
        this.appointmentService = appointmentService;
        this.authService = authService;
    }

    @GetMapping
    public List<AppointmentResponse> list(HttpServletRequest request) {
        UserAccount user = authService.requireUser(request);
        return appointmentService.list(user);
    }

    @GetMapping("/{id}")
    public AppointmentResponse detail(HttpServletRequest request, @PathVariable Long id) {
        UserAccount user = authService.requireUser(request);
        return appointmentService.detail(user, id);
    }

    @PostMapping
    public AppointmentResponse create(HttpServletRequest request, @Valid @RequestBody AppointmentCreateRequest body) {
        UserAccount user = authService.requireUser(request);
        return appointmentService.create(user, body);
    }

    @PostMapping("/{id}/cancel")
    public AppointmentResponse cancel(HttpServletRequest request, @PathVariable Long id) {
        UserAccount user = authService.requireUser(request);
        return appointmentService.cancel(user, id);
    }
}
