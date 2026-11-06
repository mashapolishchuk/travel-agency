package com.epam.finaltask.config;


import io.swagger.v3.oas.models.PathItem;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.HttpSecurityBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;


@Configuration
@EnableWebSecurity
public class ApplicationConfig {


    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.GET, "/api/vouchers").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/vouchers").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/vouchers").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/vouchers/updateVoucher)").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PATCH, "/api/vouchers/updateVoucherStatus)").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/vouchers/{id}/hot-status)").hasAnyRole("ADMIN", "MANAGER")
                        .anyRequest().authenticated()
                );
        return http.build();
    }
}
