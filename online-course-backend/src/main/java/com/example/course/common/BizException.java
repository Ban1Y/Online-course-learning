package com.example.course.common;

import lombok.Getter;

/**
 * 业务异常：service 层直接抛出，由 GlobalExceptionHandler 统一转成 Result
 *
 * 例：throw new BizException("作业已截止，不能再提交");
 *     throw new BizException(403, "只能操作自己创建的课程");
 */
@Getter
public class BizException extends RuntimeException {

    private final int code;

    public BizException(String message) {
        this(400, message);
    }

    public BizException(int code, String message) {
        super(message);
        this.code = code;
    }
}
