package com.igor.cms.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// Spring MVC configuration to serve uploaded files from disk
@Configuration
public class MvcConfig implements WebMvcConfigurer {

    private final FileStorageProperties fileStorageProperties;

    // Inject our central file storage configuration
    public MvcConfig(FileStorageProperties fileStorageProperties) {
        this.fileStorageProperties = fileStorageProperties;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Dynamically map /uploads/** URL to the folder on disk defined in properties
        // This allows accessing uploaded files via browser
        String uploadPath = "file:///" + fileStorageProperties.getDir().replace("\\", "/") + "/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadPath);

        // Example:
        // If app.upload.dir = C:/Users/igtodorovic/Desktop/archive
        // URL: http://localhost:8080/uploads/myfile.pdf
        // serves file: C:/Users/igtodorovic/Desktop/archive/myfile.pdf
    }
}
