package com.epam.finaltask.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContext;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;
import org.springframework.web.servlet.i18n.LocaleChangeInterceptor;

import java.time.Duration;
import java.util.List;
import java.util.Locale;

@Configuration
public class I18nConfig implements WebMvcConfigurer {

    public static final String LOCALE_COOKIE = "APP_LOCALE";
    public static final String LANG_PARAM = "lang";
    public static final Locale DEFAULT_LOCALE = Locale.of("uk");
    public static final List<Locale> SUPPORTED_LOCALES = List.of(Locale.ENGLISH, DEFAULT_LOCALE);

    @Value("${server.ssl.enabled:false}")
    private boolean sslEnabled;

    @Bean
    public LocaleResolver localeResolver() {
        CookieLocaleResolver resolver = new CookieLocaleResolver(LOCALE_COOKIE) {
            @Override
            public void setLocaleContext(@NonNull HttpServletRequest request, @Nullable HttpServletResponse response,
                                         @Nullable LocaleContext localeContext) {
                Locale requested = localeContext != null ? localeContext.getLocale() : null;
                super.setLocaleContext(request, response, requested == null || isSupported(requested)
                        ? localeContext
                        : () -> DEFAULT_LOCALE);
            }
        };
        resolver.setDefaultLocale(DEFAULT_LOCALE);
        resolver.setCookieMaxAge(Duration.ofDays(365));
        resolver.setCookiePath("/");
        resolver.setCookieSecure(sslEnabled);
        return resolver;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        LocaleChangeInterceptor interceptor = new LocaleChangeInterceptor();
        interceptor.setParamName(LANG_PARAM);
        interceptor.setIgnoreInvalidLocale(true);
        registry.addInterceptor(interceptor);
    }

    public static boolean isSupported(Locale locale) {
        return SUPPORTED_LOCALES.stream()
                .anyMatch(supported -> supported.getLanguage().equals(locale.getLanguage()));
    }
}
