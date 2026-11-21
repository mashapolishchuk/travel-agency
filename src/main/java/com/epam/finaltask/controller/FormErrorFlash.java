package com.epam.finaltask.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Передає помилки валідації по полях через redirect, щоб шаблон підсвітив
 * невалідні поля у формі/модалці з id = formId (див. fragments/form-errors).
 */
@Component
@RequiredArgsConstructor
public class FormErrorFlash {

    private final MessageSource messageSource;

    public void add(RedirectAttributes redirectAttributes, BindingResult bindingResult,
                    Map<String, String> formData, String formId) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (FieldError error : bindingResult.getFieldErrors()) {
            fieldErrors.putIfAbsent(error.getField(),
                    messageSource.getMessage(error, LocaleContextHolder.getLocale()));
        }
        redirectAttributes.addFlashAttribute("fieldErrors", fieldErrors);
        redirectAttributes.addFlashAttribute("formData", formData);
        redirectAttributes.addFlashAttribute("errorForm", formId);
    }
}
