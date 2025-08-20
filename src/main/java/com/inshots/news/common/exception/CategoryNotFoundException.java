package com.inshots.news.common.exception;

import com.inshots.news.feed.enums.ErrorCode;

public class CategoryNotFoundException extends ApplicationException{
    public CategoryNotFoundException(String messsage, ErrorCode errorCode) {
        super(messsage, errorCode);
    }
}
