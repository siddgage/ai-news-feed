package com.inshots.news.common.handler;

import com.inshots.news.common.exception.ApplicationException;
import com.inshots.news.feed.dto.ExceptionResponseDto;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class ErrorHandler {

    @ExceptionHandler(ApplicationException.class)
    public ExceptionResponseDto handleApplicationException(ApplicationException e){
        return e.getResponse();
    }

//    @ExceptionHandler(RuntimeException.class)
//    public ExceptionResponseDto handleRunTimeException(RuntimeException e){
//        return new ExceptionResponseDto(e.getMessage(),"runtime exception", LocalDateTime.now());
//    }
}
