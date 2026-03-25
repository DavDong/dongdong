package com.dd.admin.common;

import lombok.Getter;

/**
 * 业务异常，用于抛出带状态码的业务错误
 */
@Getter
public class BizException extends RuntimeException {
    private final int code;

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(String message) {
        super(message);
        this.code = 400;
    }
}
