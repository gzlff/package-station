package com.station.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;

@Component
@ConfigurationProperties(prefix = "app.upload")
public class UploadProperties {

    private String path = "uploads";
    private String urlPrefix = "/uploads";
    private File baseDir;

    @PostConstruct
    public void init() {
        File base = new File(path);
        if (!base.isAbsolute()) {
            base = new File(System.getProperty("user.dir"), path);
        }
        if (!base.exists() && !base.mkdirs()) {
            throw new IllegalStateException("无法创建上传目录: " + base.getAbsolutePath());
        }
        this.baseDir = base;
        this.path = base.getAbsolutePath();
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public void setUrlPrefix(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }

    public File getBaseDir() {
        return baseDir;
    }
}
