package com.epam.finaltask.config;

import com.epam.finaltask.exception.ErrorMessages;
import org.springframework.boot.web.error.ErrorPage;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.boot.web.server.servlet.ConfigurableServletWebServerFactory;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorViewResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class WebServerErrorConfig {

    private static final String GENERIC_ERROR_VIEW = "error/error";

    // Помилки рівня контейнера (напр. некоректний URL) теж віддаємо через нашу сторінку помилки
    @Bean
    public WebServerFactoryCustomizer<ConfigurableServletWebServerFactory> badRequestErrorPageCustomizer() {
        return factory -> factory.addErrorPages(new ErrorPage(HttpStatus.BAD_REQUEST, "/error"));
    }

    // error/<status>.html, якщо існує, інакше error/error.html; повідомлення контейнера підміняємо безпечним локалізованим
    @Bean
    public ErrorViewResolver errorViewResolver(ErrorMessages errorMessages) {
        return (request, status, model) -> {
            String specificView = "error/" + status.value();
            boolean hasSpecificTemplate = new ClassPathResource("templates/" + specificView + ".html").exists();
            Map<String, Object> safeModel = new HashMap<>(model);
            safeModel.put("message", errorMessages.forStatus(status.value()));
            return new ModelAndView(hasSpecificTemplate ? specificView : GENERIC_ERROR_VIEW, safeModel);
        };
    }
}
