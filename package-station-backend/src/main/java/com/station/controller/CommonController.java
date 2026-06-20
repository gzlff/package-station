package com.station.controller;

import com.station.common.Result;
import com.station.entity.CourierCompany;
import com.station.service.CourierCompanyService;
import com.station.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/common")
public class CommonController {

    @Autowired
    private FileUploadService fileUploadService;

    @Autowired
    private CourierCompanyService courierCompanyService;

    @PostMapping("/upload")
    public Result<Map<String, Object>> upload(@RequestParam("files") MultipartFile[] files) {
        List<String> urls = fileUploadService.uploadImages(files);
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("urls", urls);
        return Result.success("上传成功", data);
    }

    @GetMapping("/couriers")
    public Result<List<CourierCompany>> couriers() {
        return Result.success(courierCompanyService.listAll());
    }
}
