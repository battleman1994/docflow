package com.docflow.auth.controller;

import com.docflow.auth.service.AuthService;
import com.docflow.common.dto.ApiResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    record SendCodeRequest(@NotBlank String phone) {}
    record LoginPhoneRequest(@NotBlank String phone, @NotBlank String code) {}
    record OAuthRequest(@NotBlank String code) {}
    record BindPhoneRequest(@NotBlank String phone, @NotBlank String code) {}
    record RefreshRequest(@NotBlank String refreshToken) {}
    record LogoutRequest(@NotBlank String refreshToken) {}

    @PostMapping("/send-code")
    public ApiResponse<Map<String, String>> sendCode(@Valid @RequestBody SendCodeRequest req) {
        String code = authService.sendCode(req.phone);
        return ApiResponse.ok(Map.of("success", "true", "code", code != null ? code : ""));
    }

    @PostMapping("/login/phone")
    public ApiResponse<Map<String, Object>> loginByPhone(@Valid @RequestBody LoginPhoneRequest req) {
        var result = authService.loginByPhone(req.phone, req.code);
        return ApiResponse.ok(result);
    }

    @PostMapping("/login/wechat")
    public ApiResponse<Map<String, Object>> loginByWechat(@Valid @RequestBody OAuthRequest req) {
        var result = authService.loginByWechat(req.code);
        return ApiResponse.ok(result);
    }

    @PostMapping("/login/alipay")
    public ApiResponse<Map<String, Object>> loginByAlipay(@Valid @RequestBody OAuthRequest req) {
        var result = authService.loginByAlipay(req.code);
        return ApiResponse.ok(result);
    }

    @PostMapping("/bind-phone")
    public ApiResponse<Map<String, Object>> bindPhone(
            Authentication auth,
            @Valid @RequestBody BindPhoneRequest req) {
        Long userId = (Long) auth.getPrincipal();
        var result = authService.bindPhone(userId, req.phone, req.code);
        return ApiResponse.ok(result);
    }

    @PostMapping("/refresh")
    public ApiResponse<Map<String, String>> refresh(@Valid @RequestBody RefreshRequest req) {
        var result = authService.refreshAccessToken(req.refreshToken);
        return ApiResponse.ok(result);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody LogoutRequest req) {
        authService.logout(req.refreshToken);
        return ApiResponse.ok(null);
    }

    @GetMapping("/profile")
    public ApiResponse<?> profile(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        var user = authService.getProfile(userId);
        return ApiResponse.ok(user);
    }
}
