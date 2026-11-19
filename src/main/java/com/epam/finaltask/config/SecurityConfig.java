package com.epam.finaltask.config;


import com.epam.finaltask.security.JwtAuthenticationFilter;
import com.epam.finaltask.security.JwtService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import static com.epam.finaltask.model.enums.UserRole.*;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                   JwtService jwtService,
                                                   UserDetailsService userDetailsService) {
        JwtAuthenticationFilter jwtAuthenticationFilter = new JwtAuthenticationFilter(jwtService, userDetailsService);

//        CookieCsrfTokenRepository cookieCsrfTokenRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
//        cookieCsrfTokenRepository.setCookiePath("/");
//        CsrfTokenRequestAttributeHandler csrfRequestHandler = new CsrfTokenRequestAttributeHandler();
//        csrfRequestHandler.setCsrfRequestAttributeName(null);

        http
                .csrf(csrf ->
                        csrf.disable()
//                                .csrfTokenRepository(cookieCsrfTokenRepository)
//                                .csrfTokenRequestHandler(csrfRequestHandler)
                                )

                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/register", "/about-us", "/logout","/error").permitAll()
                        .requestMatchers(HttpMethod.PATCH, "/management/tours/{id}/hot").hasAnyRole(ADMIN.name(), MANAGER.name())
                        .requestMatchers(HttpMethod.PATCH, "/management/tours/{id}/availability").hasAnyRole(ADMIN.name(), MANAGER.name())
                        .requestMatchers(HttpMethod.PATCH, "/management/tours/{id}").hasAnyRole(ADMIN.name())
                        .requestMatchers("/management/tours/new").hasRole(ADMIN.name())
                        .requestMatchers(HttpMethod.GET, "/management/tours").hasAnyRole(ADMIN.name(), MANAGER.name())

                        .requestMatchers("/management/users").hasAnyRole(ADMIN.name(), MANAGER.name())
                        .requestMatchers("/management/users/**").hasRole(ADMIN.name())

                        .requestMatchers("/management/vouchers/**").hasAnyRole(ADMIN.name(), MANAGER.name())

                        .requestMatchers(HttpMethod.POST, "/profile/top-up").hasRole(USER.name())
                        .requestMatchers("/profile").hasAnyRole(ADMIN.name(), MANAGER.name(), USER.name())

                        .requestMatchers("/my-vouchers").hasRole(USER.name())
                        .requestMatchers("/vouchers/**").hasRole(USER.name())


                        .requestMatchers(HttpMethod.POST, "/reviews").hasRole(USER.name())

                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint((request, response, authException) ->
                                response.sendRedirect(request.getContextPath() + "/login")))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}