package ru.castroy10.spring2fa.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private RedisService redisService;

    private static final String USER = "user";
    private static final String ATTEMPT_KEY = RedisService.ATTEMPT + USER;
    private static final String BLOCKED_KEY = RedisService.BLOCKED + USER;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(redisService, "TIMEOUT", Duration.ofMinutes(1));
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("ProcessFailedAttempt: First failure, decrements counter")
    void processFailedAttempt_FirstFail() {
        final int maxAttempt = 3;

        when(valueOperations.setIfAbsent(eq(ATTEMPT_KEY), eq("3"), any(Duration.class))).thenReturn(true);
        when(valueOperations.decrement(ATTEMPT_KEY)).thenReturn(2L);

        final long result = redisService.processFailedAttempt(USER, maxAttempt);

        assertThat(result).isEqualTo(2L);
        verify(valueOperations, never()).set(eq(BLOCKED_KEY), anyString(), any(Duration.class));
    }

    @Test
    @DisplayName("ProcessFailedAttempt: Exhausted attempts -> Block user")
    void processFailedAttempt_BlockUser() {
        final int maxAttempt = 3;
        when(valueOperations.decrement(ATTEMPT_KEY)).thenReturn(0L);

        final long result = redisService.processFailedAttempt(USER, maxAttempt);

        assertThat(result).isEqualTo(0L);
        verify(valueOperations).set(eq(BLOCKED_KEY), eq(USER), any(Duration.class));
    }
}
