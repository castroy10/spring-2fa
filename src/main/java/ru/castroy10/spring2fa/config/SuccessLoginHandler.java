package ru.castroy10.spring2fa.config;

import jakarta.annotation.Nonnull;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import ru.castroy10.spring2fa.service.AuthService;
import ru.castroy10.spring2fa.service.PinService;

@Component
@RequiredArgsConstructor
public class SuccessLoginHandler implements AuthenticationSuccessHandler {

    private final AuthService authService;
    private final PinService pinService;

    @Override
    public void onAuthenticationSuccess(
            final @Nonnull HttpServletRequest request,
            final @Nonnull HttpServletResponse response,
            final @Nonnull Authentication authentication) throws IOException {

        authService.setPreAuth(authentication);
        pinService.generatePin(authentication.getName());
        response.sendRedirect("/second");
    }

}
