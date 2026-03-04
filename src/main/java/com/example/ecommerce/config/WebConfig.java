package com.example.ecommerce.config; // Thay đổi package cho đúng với cấu trúc dự án của bạn

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// ✅ BƯỚC 1: THÊM CÁC DÒNG IMPORT NÀY
import jakarta.servlet.MultipartConfigElement;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.util.unit.DataSize;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cấu hình để phục vụ các file từ thư mục 'uploads'
        // URL pattern: /uploads/**
        // Physical location: file:./uploads/
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }

    // ✅ BƯỚC 2: THÊM TOÀN BỘ PHƯƠNG THỨC BEAN NÀY VÀO
    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        // Đặt các giới hạn tương tự như trong application.properties để đảm bảo đồng bộ
        factory.setMaxFileSize(DataSize.ofMegabytes(10));
        factory.setMaxRequestSize(DataSize.ofMegabytes(12));
        return factory.createMultipartConfig();
    }
}