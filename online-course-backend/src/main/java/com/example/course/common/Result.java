package com.example.course.common;

import lombok.Data;

/**
 * 统一响应体：所有接口都返回这个结构
 *
 * { "code": 0, "msg": "success", "data": ... }
 */
@Data
public class Result<T> {

    /** 0 成功；401 未登录；403 无权限；400 业务校验失败；500 服务器异常 */
    private int code;
    private String msg;
    private T data;

    public static <T> Result<T> ok() {
        return ok(null);
    }

    public static <T> Result<T> ok(T data) {
        Result<T> r = new Result<>();
        r.code = 0;
        r.msg = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> fail(int code, String msg) {
        Result<T> r = new Result<>();
        r.code = code;
        r.msg = msg;
        return r;
    }
}
