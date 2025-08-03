package com.ali.equipe.Config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry
                .addResourceHandler("/uploads/**")
                .addResourceLocations("file:uploads/");

        // Mapping spécifique pour les équipes (optionnel mais plus clair)
        registry
                .addResourceHandler("/uploads/equipes/**")
                .addResourceLocations("file:uploads/equipes/");
    }
}