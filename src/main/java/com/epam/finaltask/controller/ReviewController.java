package com.epam.finaltask.controller;


import com.epam.finaltask.dto.review.ReviewRequestDto;
import com.epam.finaltask.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping
    public String leaveReview(
            @Valid @ModelAttribute ReviewRequestDto reviewDto,
            RedirectAttributes redirectAttributes
    ){
        reviewService.createReview(reviewDto);
        redirectAttributes.addFlashAttribute("successMessage", "Дякуємо! Ваш відгук успішно додано.");
        return "redirect:/tours/" + reviewDto.getTourId();
    }
}
