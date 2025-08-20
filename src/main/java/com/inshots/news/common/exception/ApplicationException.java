package com.inshots.news.common.exception;

import com.inshots.news.feed.dto.ExceptionResponseDto;
import com.inshots.news.feed.enums.ErrorCode;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplicationException extends RuntimeException {

    final String message;
    final ErrorCode errorCode;
    final LocalDateTime time;

    public ApplicationException(String message, ErrorCode errorCode) {
        this.message = message;
        this.errorCode = errorCode;
        time = LocalDateTime.now();
    }

    public ExceptionResponseDto getResponse() {
        return ExceptionResponseDto.builder()
                .message(message)
                .errorCode(errorCode.name())
                .time(time)
                .build();
    }

}
