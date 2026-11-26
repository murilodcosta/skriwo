package com.murilodcosta.skriwo.config;

import com.murilodcosta.skriwo.interceptor.RateLimitInterceptor;
import com.murilodcosta.skriwo.service.RateLimitingService;
import com.murilodcosta.skriwo.util.ClientIpResolver;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@Import({RateLimitInterceptor.class, ClientIpResolver.class, RateLimitingService.class})
public class WebMvcConfig implements WebMvcConfigurer {

    private final RateLimitInterceptor rateLimitInterceptor;

    public WebMvcConfig(RateLimitInterceptor rateLimitInterceptor) {
        this.rateLimitInterceptor = rateLimitInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)
                .addPathPatterns("/api/pads/**");
    }
}
