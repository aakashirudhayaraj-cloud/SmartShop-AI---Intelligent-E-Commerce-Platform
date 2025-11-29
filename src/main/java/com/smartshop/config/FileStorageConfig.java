package com.smartshop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class FileStorageConfig implements WebMvcConfigurer {
    
    @Value("${app.file-storage.product-images:./products/}")
    private String productImagesPath;
    
    @Value("${app.file-storage.user-avatars:./avatars/}")
    private String userAvatarsPath;
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/products/**")
                .addResourceLocations("file:" + productImagesPath);
        
        registry.addResourceHandler("/avatars/**")
                .addResourceLocations("file:" + userAvatarsPath);
        
        // Create default directories if they don't exist
        createDirectoriesIfNotExist();
    }
    
    private void createDirectoriesIfNotExist() {
        try {
            java.nio.file.Path productsPath = java.nio.file.Paths.get(productImagesPath);
            java.nio.file.Path avatarsPath = java.nio.file.Paths.get(userAvatarsPath);
            
            if (!java.nio.file.Files.exists(productsPath)) {
                java.nio.file.Files.createDirectories(productsPath);
                System.out.println("Created products directory: " + productsPath.toAbsolutePath());
            }
            
            if (!java.nio.file.Files.exists(avatarsPath)) {
                java.nio.file.Files.createDirectories(avatarsPath);
                System.out.println("Created avatars directory: " + avatarsPath.toAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error creating directories: " + e.getMessage());
        }
    }
}