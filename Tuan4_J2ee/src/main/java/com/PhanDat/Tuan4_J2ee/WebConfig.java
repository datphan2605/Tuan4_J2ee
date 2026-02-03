package com.PhanDat.Tuan4_J2ee;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // Cấu hình đường dẫn: Khi gọi /images/** sẽ đọc trực tiếp từ thư mục mã nguồn
        // "file:src/main/resources/static/images/" trỏ thẳng vào folder trong máy bạn
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:src/main/resources/static/images/");
    }
}