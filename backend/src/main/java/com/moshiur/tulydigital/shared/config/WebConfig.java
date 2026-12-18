package com.moshiur.tulydigital.shared.config;

import com.moshiur.tulydigital.shared.storage.FileProperties;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String uploadDir;

    public WebConfig(FileProperties fileProperties) {
        this.uploadDir = fileProperties.getUploadDir();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded files from an external directory
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");

        // Get the JAR's execution directory (safer than getProtectionDomain)
        String jarDir = System.getProperty("user.dir");
        File externalResourcesDir = new File(jarDir, "resources");

        if (externalResourcesDir.exists() && externalResourcesDir.isDirectory()) {
            // Serve external "resources" folder if it exists
            String externalPath = "file:" + externalResourcesDir.getAbsolutePath() + "/";
            registry.addResourceHandler("/**")
                    .addResourceLocations(externalPath);
            
        } else {
            // Fallback to internal static resources
            registry.addResourceHandler("/**")
                    .addResourceLocations("classpath:/static/")
                    .setCachePeriod(0);
            
        }
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/{spring:\\w+}")
                .setViewName("forward:/index.html");

    }
}

