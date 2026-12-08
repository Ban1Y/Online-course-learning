package com.example.course.security;

import com.example.course.common.RequireRole;
import com.example.course.common.Result;
import com.example.course.common.UserContext;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * 登录拦截器：
 * 1. 校验 Authorization: Bearer <token>
 * 2. 解析出用户信息放进 UserContext
 * 3. 检查 @RequireRole 注解
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private static final String BEARER = "Bearer ";

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行非 Controller 请求（静态资源、swagger 等）
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 1. 取 token
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith(BEARER)) {
            return reject(response, 401, "未登录，请先登录");
        }

        // 2. 解析 token
        Claims claims;
        try {
            claims = jwtUtil.parse(header.substring(BEARER.length()).trim());
        } catch (Exception e) {
            log.debug("token 解析失败: {}", e.getMessage());
            return reject(response, 401, "登录已失效，请重新登录");
        }

        String role = claims.get("role", String.class);
        UserContext.LoginUser user = new UserContext.LoginUser(
                Long.valueOf(claims.getSubject()),
                claims.get("username", String.class),
                claims.get("realName", String.class),
                role
        );
        UserContext.set(user);

        // 3. 角色校验：方法上的注解优先，其次看类上
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null && Arrays.stream(requireRole.value()).noneMatch(r -> r.equals(role))) {
            return reject(response, 403, "无权限访问该接口");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /** 直接往响应里写 JSON，避免再走一遍异常处理 */
    private boolean reject(HttpServletResponse response, int code, String msg) throws Exception {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.fail(code, msg)));
        return false;
    }
}
