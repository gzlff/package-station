package com.station.controller;

import com.station.common.PageResult;
import com.station.common.Result;
import com.station.dto.UserSaveRequest;
import com.station.entity.CourierCompany;
import com.station.entity.OperationLog;
import com.station.entity.SysUser;
import com.station.service.CourierCompanyService;
import com.station.service.OperationLogService;
import com.station.service.UserService;
import com.station.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminManageController {

    @Autowired
    private UserService userService;

    @Autowired
    private CourierCompanyService courierCompanyService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/users")
    public Result<PageResult<SysUser>> userPage(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) String role,
                                                 @RequestParam(defaultValue = "1") long current,
                                                 @RequestParam(defaultValue = "10") long size) {
        UserContext.requireAdmin();
        return Result.success(userService.page(keyword, role, current, size));
    }

    @PostMapping("/users")
    public Result<Void> saveUser(@Validated @RequestBody UserSaveRequest request, HttpServletRequest httpRequest) {
        UserContext.requireAdmin();
        userService.save(request, UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("保存成功", null);
    }

    @PutMapping("/users/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body,
                                         HttpServletRequest httpRequest) {
        UserContext.requireAdmin();
        userService.updateStatus(id, body.get("status"), UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("状态更新成功", null);
    }

    @DeleteMapping("/users/{id}")
    public Result<Void> deleteUser(@PathVariable Long id, HttpServletRequest httpRequest) {
        UserContext.requireAdmin();
        userService.delete(id, UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("删除成功", null);
    }

    @GetMapping("/couriers")
    public Result<List<CourierCompany>> courierList() {
        UserContext.requireAdmin();
        return Result.success(courierCompanyService.listAllIncludeDisabled());
    }

    @PostMapping("/couriers")
    public Result<Void> saveCourier(@RequestBody CourierCompany company) {
        UserContext.requireAdmin();
        courierCompanyService.save(company, UserContext.getUserId(), UserContext.getUserName(), "");
        return Result.success("保存成功", null);
    }

    @DeleteMapping("/couriers/{id}")
    public Result<Void> deleteCourier(@PathVariable Long id) {
        UserContext.requireAdmin();
        courierCompanyService.delete(id);
        return Result.success("删除成功", null);
    }

    @GetMapping("/logs")
    public Result<PageResult<OperationLog>> logPage(@RequestParam(required = false) String keyword,
                                                     @RequestParam(defaultValue = "1") long current,
                                                     @RequestParam(defaultValue = "10") long size) {
        UserContext.requireAdmin();
        return Result.success(operationLogService.page(keyword, current, size));
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
