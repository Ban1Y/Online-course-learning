package com.example.course.common;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 角色校验注解，标在 Controller 类或方法上。
 *
 * 例：@RequireRole(RoleConstant.TEACHER)
 * 由 LoginInterceptor 统一检查，不通过返回 403。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole {

    /** 允许访问的角色，写多个表示"其中之一即可" */
    String[] value();
}
