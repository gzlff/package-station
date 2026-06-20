package com.station.controller;

import com.station.common.PageResult;
import com.station.common.Result;
import com.station.dto.PackageQueryRequest;
import com.station.entity.CourierCompany;
import com.station.entity.PackageInfo;
import com.station.service.CourierCompanyService;
import com.station.service.PackageService;
import com.station.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private PackageService packageService;

    @Autowired
    private CourierCompanyService courierCompanyService;

    @GetMapping("/packages/pending")
    public Result<List<PackageInfo>> pending(@RequestParam String phone) {
        return Result.success(packageService.listPendingByPhone(phone));
    }

    @GetMapping("/packages/history")
    public Result<PageResult<PackageInfo>> history(@RequestParam String phone,
                                                    @RequestParam(defaultValue = "1") long current,
                                                    @RequestParam(defaultValue = "10") long size) {
        PackageQueryRequest query = new PackageQueryRequest();
        query.setRecipientPhone(phone);
        query.setStatus(1);
        query.setCurrent(current);
        query.setSize(size);
        return Result.success(packageService.page(query));
    }

    @PostMapping("/packages/{id}/pickup")
    public Result<PackageInfo> pickup(@PathVariable Long id, HttpServletRequest httpRequest) {
        PackageInfo pkg = packageService.pickup(id, UserContext.getUserId(), UserContext.getUserName(), getIp(httpRequest));
        return Result.success("取件成功", pkg);
    }

    @GetMapping("/packages/{id}")
    public Result<PackageInfo> detail(@PathVariable Long id) {
        return Result.success(packageService.getDetail(id));
    }

    @GetMapping("/couriers")
    public Result<List<CourierCompany>> couriers() {
        return Result.success(courierCompanyService.listAll());
    }

    private String getIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
