package com.competition.common.interceptor;

import com.competition.common.annotation.RequireLogin;
import com.competition.common.annotation.RequireRole;
import com.competition.common.exception.BusinessException;
import com.competition.common.enums.ResultCode;
import com.competition.common.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 */
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // 检查是否需要登录
        RequireLogin requireLogin = handlerMethod.getMethodAnnotation(RequireLogin.class);
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);

        if (requireLogin == null && requireRole == null) {
            return true;
        }

        // 获取 token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        String token = authHeader.substring(7);

        // 验证 token
        try {
            if (jwtUtils.isTokenExpired(token)) {
                throw new BusinessException(ResultCode.UNAUTHORIZED);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }

        // 检查角色
        if (requireRole != null) {
            String role = jwtUtils.getRole(token);
            if (!requireRole.value().equals(role)) {
                throw new BusinessException(ResultCode.FORBIDDEN);
            }
        }

        // 将用户信息存入 request
        request.setAttribute("userId", jwtUtils.getUserId(token));
        request.setAttribute("username", jwtUtils.getUsername(token));
        request.setAttribute("role", jwtUtils.getRole(token));

        return true;
    }
}
