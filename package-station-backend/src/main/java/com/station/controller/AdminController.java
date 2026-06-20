package com.station.controller;

import com.station.common.PageResult;
import com.station.common.Result;
import com.station.dto.DashboardStatsVO;
import com.station.dto.PackageInboundRequest;
import com.station.dto.PackageQueryRequest;
import com.station.entity.PackageInfo;
import com.station.service.DashboardService;
import com.station.service.PackageService;
import com.station.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private PackageService packageService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/dashboard/stats")
    public Result<DashboardStatsVO> stats() {
        UserContext.requireAdmin();
        return Result.success(dashboardService.getStats());
    }

    @GetMapping("/packages")
    public Result<PageResult<PackageInfo>> page(PackageQueryRequest query) {
        UserContext.requireAdmin();
        return Result.success(packageService.page(query));
    }

    @GetMapping("/packages/{id}")
    public Result<PackageInfo> detail(@PathVariable Long id) {
        UserContext.requireAdmin();
        return Result.success(packageService.getDetail(id));
    }

    @PostMapping("/packages/inbound")
    public Result<PackageInfo> inbound(@Validated @RequestBody PackageInboundRequest request, HttpServletRequest httpRequest) {
        UserContext.requireAdmin();
        PackageInfo pkg = packageService.inbound(request, UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("包裹入库成功", pkg);
    }

    @PostMapping("/packages/{id}/pickup")
    public Result<PackageInfo> pickup(@PathVariable Long id, HttpServletRequest httpRequest) {
        UserContext.requireAdmin();
        PackageInfo pkg = packageService.pickup(id, UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("取件成功", pkg);
    }

    @DeleteMapping("/packages/{id}")
    public Result<Void> delete(@PathVariable Long id, HttpServletRequest httpRequest) {
        UserContext.requireAdmin();
        packageService.delete(id, UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("删除成功", null);
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
