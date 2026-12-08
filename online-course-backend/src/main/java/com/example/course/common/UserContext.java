package com.example.course.common;

/**
 * 当前登录用户上下文：拦截器解析 token 后写入，Service 层直接取值，不用层层传参
 */
public final class UserContext {

    /** 登录用户信息 */
    public record LoginUser(Long id, String username, String realName, String role) {
        public boolean isTeacher() {
            return RoleConstant.TEACHER.equals(role);
        }
    }

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        return HOLDER.get();
    }

    /** 取当前用户，未登录抛 401（正常流程下拦截器已挡住，这里是兜底） */
    public static LoginUser require() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException(401, "未登录或登录已失效");
        }
        return user;
    }

    public static Long userId() {
        return require().id();
    }

    public static boolean isTeacher() {
        return require().isTeacher();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
