package com.affiliateLink.profile.internal.Config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        
                        .requestMatchers(HttpMethod.GET, "/actuator/health/liveness", "/actuator/health/readiness").permitAll()
                        .requestMatchers("/actuator/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/v1/publishers/me/**").hasRole("PUBLISHER")
                        .requestMatchers(HttpMethod.GET, "/api/v1/advertisers/me/**", "/api/v1/campaigns/*/performance").hasRole("ADVERTISER")

                        .requestMatchers(HttpMethod.PATCH, "/api/v1/commissions/*").hasRole("ADVERTISER")

                        .requestMatchers(HttpMethod.POST, "/api/v1/postbacks").hasRole("ADVERTISER")

                        .requestMatchers(HttpMethod.GET, "/r/*").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/v1/campaigns/*/participations").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/refresh", "/api/auth/logout").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/advertisers", "/api/publishers").permitAll()

                        .requestMatchers(HttpMethod.POST, "/api/offres").hasRole("ADVERTISER")
                        .requestMatchers(HttpMethod.PUT, "/api/offres/*").hasRole("ADVERTISER")
                        .requestMatchers(HttpMethod.GET, "/api/offres", "/api/offres/*")
                        .hasAnyRole("ADVERTISER", "PUBLISHER", "ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/offres/*/campaigns").hasRole("ADVERTISER")
                        .requestMatchers(HttpMethod.PATCH, "/api/campaigns/*/status").hasRole("ADVERTISER")
                        .requestMatchers(HttpMethod.GET, "/api/campaigns")
                        .hasAnyRole("ADVERTISER", "PUBLISHER", "ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/advertisers", "/api/advertisers/*")
                        .hasAnyRole("ADVERTISER", "PUBLISHER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/publishers")
                        .hasAnyRole("ADVERTISER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/publishers/*")
                        .hasAnyRole("ADVERTISER", "PUBLISHER", "ADMIN")

                        .requestMatchers(HttpMethod.PATCH, "/api/admin/profiles/*/status").hasRole("ADMIN")


                        .anyRequest().denyAll())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}