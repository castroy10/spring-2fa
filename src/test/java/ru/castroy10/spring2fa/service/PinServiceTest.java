package ru.castroy10.spring2fa.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class PinServiceTest {

    @Mock
    private RedisService redisService;
    @Mock
    private SendPinService sendPinService;
    @InjectMocks
    private PinService pinService;

    @Captor
    private ArgumentCaptor<String> pinCaptor;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(pinService, "pinLength", 4);
    }

    @Test
    @DisplayName("GeneratePin: Generates 4-digit code and saves it")
    void generatePin_Success() {
        final String user = "user";

        pinService.generatePin(user);

        verify(redisService).savePin(eq(user), pinCaptor.capture());
        verify(sendPinService).sendPin(eq(user), eq(pinCaptor.getValue()));

        final String capturedPin = pinCaptor.getValue();
        assertThat(capturedPin).hasSize(4);
        assertThat(capturedPin).containsOnlyDigits();
    }
}
