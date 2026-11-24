package com.epam.finaltask.i18n;

import com.epam.finaltask.config.I18nConfig;
import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.exception.ErrorMessages;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.support.ResourceBundleMessageSource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringJUnitWebConfig(I18nConfigTest.TestContext.class)
class I18nConfigTest {

    private static final String ENGLISH_404 = "The requested resource does not exist or has been moved.";
    private static final String UKRAINIAN_404 = "Запитаний ресурс не існує або був переміщений.";

    @Configuration
    @EnableWebMvc
    @Import({I18nConfig.class, MessageResolver.class, ErrorMessages.class, LanguageSwitcher.class, ProbeController.class})
    static class TestContext {
        @Bean
        MessageSource messageSource() {
            ResourceBundleMessageSource source = new ResourceBundleMessageSource();
            source.setBasename("messages");
            source.setDefaultEncoding("UTF-8");
            source.setFallbackToSystemLocale(false);
            return source;
        }
    }

    @Controller
    static class ProbeController {
        @Autowired
        ErrorMessages errorMessages;
        @Autowired
        LanguageSwitcher languageSwitcher;

        @GetMapping(value = "/probe", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
        @ResponseBody
        String probe() {
            return errorMessages.forStatus(404);
        }

        @GetMapping(value = "/switch", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
        @ResponseBody
        String switchUrl() {
            return languageSwitcher.urlFor("en");
        }
    }

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void defaultsToUkrainian() throws Exception {
        mockMvc.perform(get("/probe"))
                .andExpect(status().isOk())
                .andExpect(content().string(UKRAINIAN_404));
    }

    @Test
    void langParameterSwitchesLanguageAndStoresCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/probe").param("lang", "en"))
                .andExpect(status().isOk())
                .andExpect(content().string(ENGLISH_404))
                .andReturn();

        Cookie cookie = result.getResponse().getCookie(I18nConfig.LOCALE_COOKIE);
        assertThat(cookie).isNotNull();
        assertThat(cookie.getValue()).isEqualTo("en");
        assertThat(cookie.getMaxAge()).isPositive();
    }

    @Test
    void cookieKeepsLanguageBetweenRequests() throws Exception {
        mockMvc.perform(get("/probe").cookie(new Cookie(I18nConfig.LOCALE_COOKIE, "en")))
                .andExpect(content().string(ENGLISH_404));
        mockMvc.perform(get("/probe").cookie(new Cookie(I18nConfig.LOCALE_COOKIE, "uk")))
                .andExpect(content().string(UKRAINIAN_404));
    }

    @Test
    void unsupportedLanguageFallsBackToDefault() throws Exception {
        MvcResult result = mockMvc.perform(get("/probe").param("lang", "de"))
                .andExpect(content().string(UKRAINIAN_404))
                .andReturn();

        Cookie cookie = result.getResponse().getCookie(I18nConfig.LOCALE_COOKIE);
        assertThat(cookie == null || "uk".equals(cookie.getValue())).isTrue();
    }

    @Test
    void languageSwitcherKeepsOtherQueryParameters() throws Exception {
        String url = mockMvc.perform(get("/switch?search=spain&lang=uk"))
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        assertThat(url).startsWith("/switch?").contains("search=spain").contains("lang=en").doesNotContain("lang=uk");
    }
}
