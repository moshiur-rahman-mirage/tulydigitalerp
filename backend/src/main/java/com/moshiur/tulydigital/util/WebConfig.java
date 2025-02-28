package com.moshiur.tulydigital.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String uploadDir;
    private final String configDir;

    public WebConfig(@Value("${file.upload-dir}") String uploadDir,
                     @Value("${file.config-dir}") String configDir) {
        this.uploadDir = uploadDir;
        this.configDir = configDir;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Serve uploaded files from an external directory
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadDir + "/");

        registry.addResourceHandler("/external-config/**")
                .addResourceLocations("file:" + configDir + "/");

        // Get the JAR's execution directory (safer than getProtectionDomain)
        String jarDir = System.getProperty("user.dir");
        File externalResourcesDir = new File(jarDir, "resources");

        if (externalResourcesDir.exists() && externalResourcesDir.isDirectory()) {
            // Serve external "resources" folder if it exists
            String externalPath = "file:" + externalResourcesDir.getAbsolutePath() + "/";
            registry.addResourceHandler("/**")
                    .addResourceLocations(externalPath);
            System.out.println("Serving static resources from external folder: " + externalPath);
        } else {
            // Fallback to internal static resources
            registry.addResourceHandler("/**")
                    .addResourceLocations("classpath:/static/")
                    .setCachePeriod(0);
            System.out.println("Serving static resources from inside the JAR.");
        }
    }

    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        registry.addViewController("/{spring:\\w+}")
                .setViewName("forward:/index.html");

    }
}

