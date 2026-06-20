package com.station.controller;

import com.station.common.Result;
import com.station.dto.LoginRequest;
import com.station.dto.LoginResponse;
import com.station.entity.SysUser;
import com.station.service.AuthService;
import com.station.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Validated @RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        return Result.success(authService.login(request, getIp(httpRequest)));
    }

    @GetMapping("/info")
    public Result<SysUser> info() {
        return Result.success(authService.getCurrentUser(UserContext.getUserId()));
    }

    @PutMapping("/password")
    public Result<Void> updatePassword(@RequestBody Map<String, String> body) {
        authService.updatePassword(UserContext.getUserId(), body.get("oldPassword"), body.get("newPassword"));
        return Result.success("密码修改成功", null);
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
