package com.station.util;

import com.station.config.AuthInterceptor;
import com.station.common.BusinessException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.servlet.http.HttpServletRequest;

public class UserContext {

    private UserContext() {
    }

    public static Long getUserId() {
        HttpServletRequest request = getRequest();
        Object userId = request.getAttribute(AuthInterceptor.USER_ID);
        if (userId == null) {
            throw new BusinessException("未获取到登录用户信息");
        }
        return (Long) userId;
    }

    public static String getUserRole() {
        HttpServletRequest request = getRequest();
        Object role = request.getAttribute(AuthInterceptor.USER_ROLE);
        return role == null ? null : role.toString();
    }

    public static String getUserName() {
        HttpServletRequest request = getRequest();
        Object name = request.getAttribute(AuthInterceptor.USER_NAME);
        return name == null ? null : name.toString();
    }

    public static void requireAdmin() {
        if (!"ADMIN".equals(getUserRole())) {
            throw new BusinessException("无管理员权限");
        }
    }

    private static HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException("请求上下文不存在");
        }
        return attributes.getRequest();
    }
}
