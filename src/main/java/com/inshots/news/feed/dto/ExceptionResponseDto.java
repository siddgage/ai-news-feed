package com.inshots.news.feed.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record ExceptionResponseDto(String message, String errorCode,
                                   @JsonFormat(pattern = "dd-MM-yyyy hh:mm:ss", shape = JsonFormat.Shape.STRING) LocalDateTime time) {

}
