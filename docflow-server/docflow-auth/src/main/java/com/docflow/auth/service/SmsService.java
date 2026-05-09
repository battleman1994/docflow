package com.docflow.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SmsService {

    private final StringRedisTemplate redisTemplate;
    private final SecureRandom random = new SecureRandom();
    private static final String CODE_PREFIX = "sms:code:";
    private static final String RATE_PREFIX = "sms:rate:";
    private static final int CODE_EXPIRY_MINUTES = 5;
    private static final int RATE_LIMIT_SECONDS = 60;

    public SmsService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public void sendVerificationCode(String phone) {
        String rateKey = RATE_PREFIX + phone;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(rateKey))) {
            Long ttl = redisTemplate.getExpire(rateKey, TimeUnit.SECONDS);
            throw new RuntimeException("请" + (ttl != null ? ttl : 60) + "秒后再试");
        }

        String code = String.format("%06d", random.nextInt(1_000_000));
        redisTemplate.opsForValue().set(
                CODE_PREFIX + phone, code, CODE_EXPIRY_MINUTES, TimeUnit.MINUTES);
        redisTemplate.opsForValue().set(
                rateKey, "1", RATE_LIMIT_SECONDS, TimeUnit.SECONDS);

        log.info("SMS code sent to {}: {} (mock — integrate Aliyun SMS SDK in production)", phone, code);
    }

    public boolean verifyCode(String phone, String code) {
        String key = CODE_PREFIX + phone;
        String stored = redisTemplate.opsForValue().get(key);
        if (stored != null && stored.equals(code)) {
            redisTemplate.delete(key);
            return true;
        }
        return false;
    }

    public void consumeCode(String phone, String code) {
        if (!verifyCode(phone, code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
    }
}
