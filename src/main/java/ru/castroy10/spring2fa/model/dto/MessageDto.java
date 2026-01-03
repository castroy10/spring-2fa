package ru.castroy10.spring2fa.model.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class MessageDto {

    private String text;
    private String attempt;
    private boolean success;

    public static MessageDto success() {
        return MessageDto.builder()
                         .success(true)
                         .build();
    }

    public static MessageDto error(final String text) {
        return MessageDto.builder()
                         .text(text)
                         .success(false)
                         .build();
    }

    public static MessageDto error(final String text, final String attempt) {
        return MessageDto.builder()
                         .text(text)
                         .attempt(attempt)
                         .success(false)
                         .build();
    }

}
