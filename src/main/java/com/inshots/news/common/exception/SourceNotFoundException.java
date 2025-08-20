package com.inshots.news.common.exception;

import com.inshots.news.feed.enums.ErrorCode;

public class SourceNotFoundException extends ApplicationException{
    public SourceNotFoundException(String message, ErrorCode errorCode) {
        super(message, errorCode);
    }
}
