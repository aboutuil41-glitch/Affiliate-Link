package com.affiliateLink.affiliate.internal.config;

import com.affiliateLink.affiliate.internal.services.PostbackRateLimiter;
import com.affiliateLink.common.exception.TooManyRequestsException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class RateLimitConfig implements WebMvcConfigurer {

    private final PostbackRateLimiter limiter;

    RateLimitConfig(PostbackRateLimiter limiter) {
        this.limiter = limiter;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {

            private final Logger log = LoggerFactory.getLogger(RateLimitConfig.class);

            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                                     Object handler) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth == null) {
                    return true;
                }
                long wait = limiter.tryAcquire(auth.getName());
                if (wait > 0) {
                    log.warn("Postback rate limit reached for advertiser {}", auth.getName());
                    throw new TooManyRequestsException(wait);
                }
                return true;
            }
        }).addPathPatterns("/api/v1/postbacks");
    }
}