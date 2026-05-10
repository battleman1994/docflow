package com.docflow.auth.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class SmsService {

    private final Map<String, CodeEntry> store = new ConcurrentHashMap<>();
    private final Map<String, Long> rateLimit = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    @Autowired(required = false)
    private StringRedisTemplate redisTemplate;

    @Value("${docflow.sms.dev-mode:true}")
    private boolean devMode;

    private static final String DEV_CODE = "000000";
    private static final int CODE_EXPIRY_MINUTES = 5;
    private static final int RATE_LIMIT_SECONDS = 60;

    public String sendVerificationCode(String phone) {
        long now = System.currentTimeMillis();
        Long lastSent = rateLimit.get(phone);
        if (lastSent != null && (now - lastSent) < RATE_LIMIT_SECONDS * 1000L) {
            long remaining = RATE_LIMIT_SECONDS - (now - lastSent) / 1000;
            throw new RuntimeException("请" + remaining + "秒后再试");
        }

        String code = String.format("%06d", random.nextInt(1_000_000));
        rateLimit.put(phone, now);

        if (redisTemplate != null) {
            storeInRedis(phone, code);
        } else {
            storeInMemory(phone, code);
        }

        log.info("SMS code: phone={}, code={} (in-{})",
                phone, code, redisTemplate != null ? "redis" : "memory");
        return devMode ? code : null;
    }

    public boolean verifyCode(String phone, String code) {
        if (devMode && DEV_CODE.equals(code)) {
            return true;
        }
        if (redisTemplate != null) {
            return verifyFromRedis(phone, code);
        }
        return verifyFromMemory(phone, code);
    }

    public void consumeCode(String phone, String code) {
        if (!verifyCode(phone, code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        if (!(devMode && DEV_CODE.equals(code))) {
            if (redisTemplate != null) {
                redisTemplate.delete("sms:code:" + phone);
            } else {
                store.remove(phone);
            }
        }
    }

    private void storeInMemory(String phone, String code) {
        store.put(phone, new CodeEntry(code, System.currentTimeMillis()));
    }

    private boolean verifyFromMemory(String phone, String code) {
        CodeEntry entry = store.get(phone);
        if (entry == null) return false;
        if (System.currentTimeMillis() - entry.timestamp > CODE_EXPIRY_MINUTES * 60 * 1000L) {
            store.remove(phone);
            return false;
        }
        return entry.code.equals(code);
    }

    private void storeInRedis(String phone, String code) {
        redisTemplate.opsForValue().set("sms:code:" + phone, code, CODE_EXPIRY_MINUTES, TimeUnit.MINUTES);
        redisTemplate.opsForValue().set("sms:rate:" + phone, "1", RATE_LIMIT_SECONDS, TimeUnit.SECONDS);
    }

    private boolean verifyFromRedis(String phone, String code) {
        String stored = redisTemplate.opsForValue().get("sms:code:" + phone);
        return stored != null && stored.equals(code);
    }

    private record CodeEntry(String code, long timestamp) {}
}
