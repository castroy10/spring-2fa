package ru.castroy10.spring2fa.service;

import java.util.Objects;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import ru.castroy10.spring2fa.model.dto.MessageDto;
import ru.castroy10.spring2fa.model.enums.Role;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.argThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private RedisService redisService;
    @Mock
    private Authentication authentication;
    @Mock
    private SecurityContext securityContext;

    @InjectMocks
    private AuthService authService;

    private static final String USER = "test@user.com";
    private static final String VALID_PIN = "1234";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "MAX_ATTEMPT", 3);
        SecurityContextHolder.setContext(securityContext);
    }

    @Test
    @DisplayName("Verify2FA: Successful login with correct code")
    void verify2fa_Success() {
        when(authentication.getName()).thenReturn(USER);
        when(authentication.getPrincipal()).thenReturn(USER);
        when(authentication.getCredentials()).thenReturn("pass");
        when(redisService.isBlocked(USER)).thenReturn(false);
        when(redisService.getPin(USER)).thenReturn(VALID_PIN);

        final MessageDto result = authService.verify2fa(authentication, VALID_PIN);

        assertThat(result.isSuccess()).isTrue();
        verify(redisService).clearAttempt(USER);
        verify(securityContext).setAuthentication(argThat(auth -> 
            auth.getAuthorities().stream()
                .anyMatch(a -> Objects.equals(a.getAuthority(), Role.ROLE_2FA_AUTH.name()))
        ));
    }

    @Test
    @DisplayName("Verify2FA: Error - empty code")
    void verify2fa_EmptyCode() {
        when(authentication.getName()).thenReturn(USER);

        final MessageDto result = authService.verify2fa(authentication, "");

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getText()).contains("не может быть пустым");
        verifyNoInteractions(redisService);
    }

    @Test
    @DisplayName("Verify2FA: Error - user is blocked")
    void verify2fa_UserBlocked() {
        when(authentication.getName()).thenReturn(USER);
        when(redisService.isBlocked(USER)).thenReturn(true);

        final MessageDto result = authService.verify2fa(authentication, VALID_PIN);

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getText()).contains("заблокирован");
        verify(redisService, never()).getPin(any());
    }

    @Test
    @DisplayName("Verify2FA: Error - wrong code, attempts left")
    void verify2fa_WrongPin_AttemptsLeft() {
        when(authentication.getName()).thenReturn(USER);
        when(redisService.isBlocked(USER)).thenReturn(false);
        when(redisService.getPin(USER)).thenReturn(VALID_PIN);
        when(redisService.processFailedAttempt(USER, 3)).thenReturn(2L);

        final MessageDto result = authService.verify2fa(authentication, "9999");

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getText()).contains("Неверный код");
        assertThat(result.getAttempt()).isEqualTo("2");
    }

    @Test
    @DisplayName("Verify2FA: Error - wrong code, user gets blocked")
    void verify2fa_WrongPin_UserGetsBlocked() {
        when(authentication.getName()).thenReturn(USER);
        when(redisService.isBlocked(USER)).thenReturn(false);
        when(redisService.getPin(USER)).thenReturn(VALID_PIN);
        when(redisService.processFailedAttempt(USER, 3)).thenReturn(0L);

        final MessageDto result = authService.verify2fa(authentication, "9999");

        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getText()).contains("заблокирован");
    }

    @Test
    @DisplayName("SetPreAuth: Set preliminary role")
    void setPreAuth_Success() {
        when(authentication.getPrincipal()).thenReturn(USER);
        when(authentication.getCredentials()).thenReturn("pass");

        authService.setPreAuth(authentication);

        verify(securityContext).setAuthentication(argThat(auth ->
                auth.getAuthorities().stream()
                    .anyMatch(a -> Objects.equals(a.getAuthority(), Role.ROLE_PREAUTH.name()))
        ));
    }
}
