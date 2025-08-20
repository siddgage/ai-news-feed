package com.inshots.news.common.exception;

import com.inshots.news.feed.enums.ErrorCode;

public class InvalidScoreException extends ApplicationException{
    public InvalidScoreException(String message, ErrorCode errorCode) {
        super(message, errorCode);
    }
}
