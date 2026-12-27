package org.alev.erop.utils;

import lombok.Getter;

/**
 * 自定义业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;


    public BusinessException(final Integer code, final String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message){
        this(500, message);
    }
}
