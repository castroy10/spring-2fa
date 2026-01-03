package ru.castroy10.spring2fa.service;

import java.security.SecureRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PinService {

    @Value("${pin.length}")
    private int pinLength;

    private final RedisService redisService;
    private final SendPinService sendPinService;
    private final SecureRandom secureRandom = new SecureRandom();

    public void generatePin(final String userName) {
        final String pinCode = secureRandom.ints(pinLength, 0, 10)
                                           .collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
                                           .toString();

        redisService.savePin(userName, pinCode);
        sendPinService.sendPin(userName, pinCode);
    }

}