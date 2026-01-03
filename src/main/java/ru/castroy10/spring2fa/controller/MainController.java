package ru.castroy10.spring2fa.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.castroy10.spring2fa.service.AuthService;

@Controller
@RequiredArgsConstructor
public class MainController {

    private final AuthService authService;

    @GetMapping("/second")
    @PreAuthorize("hasRole('ROLE_PREAUTH')")
    public String second(final Authentication authentication) {
        return "second";
    }

    @PostMapping("/verify2fa")
    public String verify2fa(@RequestParam final String code, final Authentication authentication, final RedirectAttributes redirectAttributes) {
        final var messageDto = authService.verify2fa(authentication, code);
        if (messageDto.isSuccess()) {
            return "redirect:/";
        }
        redirectAttributes.addFlashAttribute("message", messageDto);
        return "redirect:/second";
    }

    @GetMapping("/")
    @PreAuthorize("hasRole('ROLE_2FA_AUTH')")
    public String index() {
        return "index";
    }

}