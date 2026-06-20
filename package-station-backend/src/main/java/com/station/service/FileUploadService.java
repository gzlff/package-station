package com.station.service;

import com.station.common.BusinessException;
import com.station.config.UploadProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class FileUploadService {

    @Autowired
    private UploadProperties uploadProperties;

    public List<String> uploadImages(MultipartFile[] files) {
        if (files == null || files.length == 0) {
            throw new BusinessException("请选择要上传的图片");
        }
        List<String> urls = new ArrayList<String>();
        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                urls.add(uploadSingle(file));
            }
        }
        if (urls.isEmpty()) {
            throw new BusinessException("上传文件无效");
        }
        return urls;
    }

    public String uploadSingle(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }
        String originalName = file.getOriginalFilename();
        String suffix = "";
        if (StringUtils.hasText(originalName) && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf("."));
        }
        if (!isImageSuffix(suffix)) {
            throw new BusinessException("仅支持 jpg、jpeg、png、gif、webp 格式图片");
        }

        String datePath = new SimpleDateFormat("yyyy/MM/dd").format(new Date());
        try {
            Path dir = Paths.get(uploadProperties.getBaseDir().getAbsolutePath(), datePath.split("/"));
            Files.createDirectories(dir);

            String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;
            Path dest = dir.resolve(fileName);
            file.transferTo(dest.toFile());

            return uploadProperties.getUrlPrefix() + "/" + datePath + "/" + fileName;
        } catch (IOException e) {
            throw new BusinessException("文件上传失败：" + e.getMessage());
        }
    }

    private boolean isImageSuffix(String suffix) {
        if (!StringUtils.hasText(suffix)) {
            return false;
        }
        String lower = suffix.toLowerCase();
        return ".jpg".equals(lower) || ".jpeg".equals(lower) || ".png".equals(lower)
                || ".gif".equals(lower) || ".webp".equals(lower);
    }
}
