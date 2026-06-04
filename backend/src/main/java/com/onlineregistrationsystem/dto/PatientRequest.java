package com.onlineregistrationsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record PatientRequest(
    @NotBlank(message = "姓名不能为空") String name,
    @Pattern(regexp = "^\\d{17}[0-9Xx]$", message = "身份证号格式不正确") String idCardNo,
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确") String phone
) {}
