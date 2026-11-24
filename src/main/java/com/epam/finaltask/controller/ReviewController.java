package com.epam.finaltask.controller;


import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.review.ReviewRequestDto;
import com.epam.finaltask.service.ReviewService;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;
    private final FormErrorFlash formErrorFlash;
    private final MessageResolver messages;

    @PostMapping
    public String leaveReview(
            @Valid @ModelAttribute ReviewRequestDto reviewDto, BindingResult bindingResult,
            @RequestParam Map<String, String> formData,
            RedirectAttributes redirectAttributes
    ){
        if (bindingResult.hasErrors()) {
            formErrorFlash.add(redirectAttributes, bindingResult, formData, "reviewForm");
            return "redirect:/tours/" + reviewDto.getTourId();
        }
        reviewService.createReview(reviewDto);
        redirectAttributes.addFlashAttribute("successMessage", messages.get("flash.review.added"));
        return "redirect:/tours/" + reviewDto.getTourId();
    }
}
