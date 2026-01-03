package ru.castroy10.spring2fa.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class SendPinService {

    public void sendPin(final String userName, final String pinCode) {
        log.info("Sending pin to {} with pin code {}", userName, pinCode);
    }

}
