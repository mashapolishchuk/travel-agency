package com.epam.finaltask.i18n;

import com.epam.finaltask.config.I18nConfig;
import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.user.LoginRequestDto;
import com.epam.finaltask.dto.user.RegisterRequestDto;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.ViewResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.spring6.view.ThymeleafViewResolver;
import org.thymeleaf.templatemode.TemplateMode;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

@SpringJUnitWebConfig(TemplateLocalizationTest.TestContext.class)
class TemplateLocalizationTest {

    @Configuration
    @EnableWebMvc
    @Import({I18nConfig.class, MessageResolver.class, LanguageSwitcher.class, PageController.class})
    static class TestContext {
        @Bean
        MessageSource messageSource() {
            ResourceBundleMessageSource source = new ResourceBundleMessageSource();
            source.setBasename("messages");
            source.setDefaultEncoding("UTF-8");
            source.setFallbackToSystemLocale(false);
            return source;
        }

        @Bean
        SpringResourceTemplateResolver templateResolver(ApplicationContext context) {
            SpringResourceTemplateResolver resolver = new SpringResourceTemplateResolver();
            resolver.setApplicationContext(context);
            resolver.setPrefix("classpath:/templates/");
            resolver.setSuffix(".html");
            resolver.setTemplateMode(TemplateMode.HTML);
            resolver.setCharacterEncoding("UTF-8");
            return resolver;
        }

        @Bean
        SpringTemplateEngine templateEngine(SpringResourceTemplateResolver templateResolver, MessageSource messageSource) {
            SpringTemplateEngine engine = new SpringTemplateEngine();
            engine.setTemplateResolver(templateResolver);
            engine.setEnableSpringELCompiler(true);
            engine.setTemplateEngineMessageSource(messageSource);
            return engine;
        }

        @Bean
        ViewResolver viewResolver(SpringTemplateEngine templateEngine) {
            ThymeleafViewResolver resolver = new ThymeleafViewResolver();
            resolver.setTemplateEngine(templateEngine);
            resolver.setCharacterEncoding("UTF-8");
            return resolver;
        }
    }

    @Controller
    static class PageController {
        @GetMapping("/login")
        String login(Model model) {
            model.addAttribute("loginForm", new LoginRequestDto());
            return "auth/login";
        }

        @GetMapping("/register")
        String register(Model model) {
            model.addAttribute("user", new RegisterRequestDto());
            return "auth/register";
        }
    }

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String render(String url, String locale) throws Exception {
        return mockMvc.perform(get(url).cookie(new Cookie(I18nConfig.LOCALE_COOKIE, locale)))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
    }

    @Test
    void loginPageIsRenderedInUkrainian() throws Exception {
        String html = render("/login?error", "uk");

        assertThat(html).contains("<html lang=\"uk\"").contains("Вхід").contains("Невірний email або пароль.");
        assertThat(html).contains("href=\"/login?error&amp;lang=en\"").contains("class=\"btn btn-outline-secondary btn-sm px-2 active\">UA");
    }

    @Test
    void loginPageIsRenderedInEnglish() throws Exception {
        String html = render("/login?error", "en");

        assertThat(html).contains("<html lang=\"en\"").contains("Sign in").contains("Invalid email or password.");
        assertThat(html).doesNotContain("Невірний");
    }

    @Test
    void registerPageIsRenderedInBothLanguages() throws Exception {
        assertThat(render("/register", "uk")).contains("Створення акаунту").contains("Зареєструватися");
        assertThat(render("/register", "en")).contains("Create an account").contains("Sign up");
    }
}
