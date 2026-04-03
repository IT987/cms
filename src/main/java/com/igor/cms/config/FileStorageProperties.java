package com.igor.cms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

// This class centralizes configuration for file storage (upload folder)
// Any property starting with "app.upload" in application.properties
// will be automatically mapped here.
@Configuration
@ConfigurationProperties(prefix = "app.upload")
public class FileStorageProperties {

    // maps to app.upload.dir from application.properties
    private String dir;

    // getter used by other components (controllers, services)
    public String getDir() {
        return dir;
    }

    // setter used by Spring Boot to inject the property value
    public void setDir(String dir) {
        this.dir = dir;
    }
}
