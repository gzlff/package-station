package com.station.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.station.common.Result;
import com.station.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String USER_ID = "userId";
    public static final String USER_ROLE = "userRole";
    public static final String USER_NAME = "userName";

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String token = request.getHeader("Authorization");
        if (StringUtils.hasText(token) && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        if (!StringUtils.hasText(token)) {
            writeError(response, "未登录或登录已过期");
            return false;
        }

        try {
            Claims claims = jwtUtil.parseToken(token);
            request.setAttribute(USER_ID, Long.valueOf(claims.get("userId").toString()));
            request.setAttribute(USER_ROLE, claims.get("role").toString());
            request.setAttribute(USER_NAME, claims.get("realName").toString());
            return true;
        } catch (Exception e) {
            writeError(response, "登录凭证无效，请重新登录");
            return false;
        }
    }

    private void writeError(HttpServletResponse response, String message) throws IOException {
        response.setStatus(200);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(message)));
    }
}
