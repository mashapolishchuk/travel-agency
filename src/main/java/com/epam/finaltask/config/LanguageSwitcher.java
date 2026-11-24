package com.epam.finaltask.config;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Будує посилання на поточну сторінку з іншою мовою (?lang=xx), зберігаючи решту query-параметрів.
 * Використовується в шаблонах як ${@languageSwitcher.urlFor('en')}.
 */
@Component("languageSwitcher")
public class LanguageSwitcher {

    public String urlFor(String lang) {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes)) {
            return "?" + I18nConfig.LANG_PARAM + "=" + lang;
        }
        HttpServletRequest request = attributes.getRequest();
        String errorUri = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        String path = StringUtils.hasText(errorUri) ? errorUri : request.getRequestURI();
        String query = StringUtils.hasText(errorUri) ? null : request.getQueryString();

        return UriComponentsBuilder.fromUriString(path)
                .query(query)
                .replaceQueryParam(I18nConfig.LANG_PARAM, lang)
                .build(true)
                .toUriString();
    }
}
