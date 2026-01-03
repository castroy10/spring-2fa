package ru.castroy10.spring2fa.service;

import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ru.castroy10.spring2fa.model.dto.MessageDto;
import ru.castroy10.spring2fa.model.enums.Role;

@Service
@RequiredArgsConstructor
public class AuthService {

    @Value("${pin.max_attempt}")
    private int MAX_ATTEMPT;
    private final RedisService redisService;

    public void setPreAuth(final Authentication authentication) {
        final Authentication newAuth = createAuthentication(authentication, Role.ROLE_PREAUTH);
        SecurityContextHolder.getContext().setAuthentication(newAuth);
    }

    public MessageDto verify2fa(final Authentication authentication, final String code) {
        final MessageDto messageDto = checkPin(authentication.getName(), code);
        if (messageDto.isSuccess()) {
            final Authentication newAuth = createAuthentication(authentication, Role.ROLE_2FA_AUTH);
            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }
        return messageDto;
    }

    private MessageDto checkPin(final String userName, final String code) {
        if (code == null || code.isBlank()) {
            return MessageDto.error("Код подтверждения не может быть пустым");
        }
        if (redisService.isBlocked(userName)) {
            return MessageDto.error("Пользователь заблокирован");
        }
        final String pin = redisService.getPin(userName);
        if (code.equals(pin)) {
            redisService.clearAttempt(userName);
            return MessageDto.success();
        } else {
            final long attemptsLeft = redisService.processFailedAttempt(userName, MAX_ATTEMPT);
            return attemptsLeft == 0
                    ? MessageDto.error("Пользователь заблокирован")
                    : MessageDto.error("Неверный код подтверждения", String.valueOf(attemptsLeft));
        }
    }

    private Authentication createAuthentication(final Authentication authentication, final Role role) {
        if (authentication == null) {
            throw new IllegalArgumentException("Authentication cannot be null");
        }

        final Object principal = authentication.getPrincipal();
        if (principal == null) {
            throw new IllegalStateException("Authentication principal cannot be null");
        }

        final List<GrantedAuthority> authorityList = new ArrayList<>();
        authorityList.add(new SimpleGrantedAuthority(role.name()));
        return new UsernamePasswordAuthenticationToken(
                principal,
                authentication.getCredentials(),
                authorityList
        );
    }

}
