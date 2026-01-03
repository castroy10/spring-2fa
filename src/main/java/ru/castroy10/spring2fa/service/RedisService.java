package ru.castroy10.spring2fa.service;

import java.time.Duration;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {

    @Value("${pin.timeout}")
    private Duration TIMEOUT;
    public static final String PIN = "pin:";
    public static final String ATTEMPT = "attempt:";
    public static final String BLOCKED = "BLOCKED:";
    private final RedisTemplate<String, String> redisTemplate;

    public void savePin(final String userName, final String pinCode) {
        redisTemplate.opsForValue().set(PIN + userName, pinCode, TIMEOUT);
    }

    public String getPin(final String userName) {
        return redisTemplate.opsForValue().get(PIN + userName);
    }

    public long processFailedAttempt(final String userName, final int maxAttempt) {
        final String key = ATTEMPT + userName;
        redisTemplate.opsForValue().setIfAbsent(key, String.valueOf(maxAttempt), TIMEOUT);
        final Long attemptsLeft = redisTemplate.opsForValue().decrement(key);

        if (attemptsLeft != null && attemptsLeft <= 0) {
            redisTemplate.opsForValue().set(BLOCKED + userName, userName, TIMEOUT);
            log.warn("User {} blocked after max attempts", userName);
            return 0;
        }
        return attemptsLeft != null ? attemptsLeft : 0;
    }

    public boolean isBlocked(final String userName) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(BLOCKED + userName));
    }

    public void clearAttempt(final String userName) {
        redisTemplate.delete(ATTEMPT + userName);
    }

}
