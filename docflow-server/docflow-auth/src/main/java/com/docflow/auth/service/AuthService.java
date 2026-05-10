package com.docflow.auth.service;

import com.docflow.auth.model.RefreshToken;
import com.docflow.auth.model.User;
import com.docflow.auth.repository.RefreshTokenRepository;
import com.docflow.auth.repository.UserRepository;
import com.docflow.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final SmsService smsService;
    private final WechatService wechatService;
    private final AlipayService alipayService;
    private final JwtService jwtService;

    // ── Send code ──
    public String sendCode(String phone) {
        if (!phone.matches("^1\\d{10}$")) {
            throw BusinessException.badRequest("请输入有效的手机号");
        }
        return smsService.sendVerificationCode(phone);
    }

    // ── Phone login ──
    @Transactional
    public Map<String, Object> loginByPhone(String phone, String code) {
        smsService.consumeCode(phone, code);
        User user = userRepository.findByPhone(phone)
                .orElseGet(() -> userRepository.save(User.builder().phone(phone).nickname("用户" + phone.substring(7)).build()));

        return buildTokenResponse(user);
    }

    // ── WeChat login ──
    @Transactional
    public Map<String, Object> loginByWechat(String code) {
        Map<String, Object> wxUser = wechatService.getUserInfo(code);
        String unionId = (String) wxUser.get("unionId");

        User user = userRepository.findByWechatUnionId(unionId).orElse(null);
        if (user != null) {
            return buildTokenResponse(user);
        }

        User newUser = User.builder()
                .wechatUnionId(unionId)
                .nickname((String) wxUser.get("nickname"))
                .avatarUrl((String) wxUser.get("avatar"))
                .build();
        userRepository.save(newUser);

        String tempToken = jwtService.generateAccessToken(newUser.getId(), "");
        return Map.of("needBindPhone", true, "accessToken", tempToken, "user", Map.of("id", newUser.getId()));
    }

    // ── Alipay login ──
    @Transactional
    public Map<String, Object> loginByAlipay(String authCode) {
        Map<String, Object> alipayUser = alipayService.getUserInfo(authCode);
        String userId = (String) alipayUser.get("userId");

        User user = userRepository.findByAlipayUserId(userId).orElse(null);
        if (user != null) {
            return buildTokenResponse(user);
        }

        User newUser = User.builder()
                .alipayUserId(userId)
                .nickname((String) alipayUser.get("nickname"))
                .avatarUrl((String) alipayUser.get("avatar"))
                .build();
        userRepository.save(newUser);

        String tempToken = jwtService.generateAccessToken(newUser.getId(), "");
        return Map.of("needBindPhone", true, "accessToken", tempToken, "user", Map.of("id", newUser.getId()));
    }

    // ── Bind phone ──
    @Transactional
    public Map<String, Object> bindPhone(Long userId, String phone, String code) {
        smsService.consumeCode(phone, code);

        if (userRepository.existsByPhone(phone)) {
            throw BusinessException.conflict("该手机号已被其他账号绑定");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
        user.setPhone(phone);
        userRepository.save(user);

        return buildTokenResponse(user);
    }

    // ── Refresh token ──
    @Transactional
    public Map<String, String> refreshAccessToken(String refreshTokenStr) {
        Long userId = jwtService.extractUserIdFromRefreshToken(refreshTokenStr);

        RefreshToken stored = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> BusinessException.unauthorized("无效的 Refresh Token"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw BusinessException.unauthorized("Refresh Token 已过期或已撤销");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));

        String newAccess = jwtService.generateAccessToken(userId, user.getPhone());
        String newRefresh = jwtService.generateRefreshToken(userId);

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        refreshTokenRepository.save(RefreshToken.builder()
                .token(newRefresh)
                .userId(userId)
                .expiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .build());

        return Map.of("accessToken", newAccess, "refreshToken", newRefresh);
    }

    // ── Logout ──
    @Transactional
    public void logout(String refreshTokenStr) {
        RefreshToken stored = refreshTokenRepository.findByToken(refreshTokenStr).orElse(null);
        if (stored != null) {
            stored.setRevoked(true);
            refreshTokenRepository.save(stored);
        }
    }

    // ── Profile ──
    public User getProfile(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> BusinessException.notFound("用户不存在"));
    }

    // ── Helpers ──
    private Map<String, Object> buildTokenResponse(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getPhone() != null ? user.getPhone() : "");
        String refreshToken = jwtService.generateRefreshToken(user.getId());

        refreshTokenRepository.save(RefreshToken.builder()
                .token(refreshToken)
                .userId(user.getId())
                .expiresAt(Instant.now().plus(30, ChronoUnit.DAYS))
                .build());

        return Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "user", user
        );
    }
}
