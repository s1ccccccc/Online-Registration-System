package com.onlineregistrationsystem.service;

import com.onlineregistrationsystem.dto.AuthResponse;
import com.onlineregistrationsystem.dto.LoginRequest;
import com.onlineregistrationsystem.dto.RegisterRequest;
import com.onlineregistrationsystem.entity.AuthSession;
import com.onlineregistrationsystem.entity.UserAccount;
import com.onlineregistrationsystem.exception.ApiException;
import com.onlineregistrationsystem.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder passwordEncoder;
    private final int tokenDays;

    public AuthService(UserMapper userMapper,
                       BCryptPasswordEncoder passwordEncoder,
                       @Value("${app.auth.token-days}") int tokenDays) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.tokenDays = tokenDays;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String phone = normalize(request.phone());
        String email = normalize(request.email());
        if (!StringUtils.hasText(phone) && !StringUtils.hasText(email)) {
            throw ApiException.badRequest("手机号或邮箱至少填写一项");
        }
        if (StringUtils.hasText(phone) && userMapper.existsByPhone(phone)) {
            throw ApiException.conflict("手机号已注册");
        }
        if (StringUtils.hasText(email) && userMapper.existsByEmail(email)) {
            throw ApiException.conflict("邮箱已注册");
        }

        UserAccount user = new UserAccount();
        user.setPhone(phone);
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        userMapper.insert(user);
        return createSession(user);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        UserAccount user = userMapper.findByPhone(request.account());
        if (user == null) {
            user = userMapper.findByEmail(request.account());
        }
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("账号或密码错误");
        }
        return createSession(user);
    }

    @Transactional(readOnly = true)
    public UserAccount requireUser(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            throw ApiException.unauthorized("请先登录");
        }
        String token = header.substring(7).trim();
        AuthSession session = userMapper.findSessionByToken(token);
        if (session == null) {
            throw ApiException.unauthorized("登录已失效");
        }
        if (session.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw ApiException.unauthorized("登录已过期");
        }
        UserAccount user = userMapper.findById(session.getUserId());
        if (user == null) {
            throw ApiException.unauthorized("登录已失效");
        }
        return user;
    }

    private AuthResponse createSession(UserAccount user) {
        AuthSession session = new AuthSession();
        session.setUserId(user.getId());
        session.setToken(UUID.randomUUID().toString().replace("-", ""));
        session.setExpiresAt(LocalDateTime.now().plusDays(tokenDays));
        userMapper.insertSession(session);
        return new AuthResponse(user.getId(), user.getPhone(), user.getEmail(), session.getToken());
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
