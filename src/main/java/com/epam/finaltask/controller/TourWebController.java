package com.epam.finaltask.controller;


import com.epam.finaltask.service.TourService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class TourWebController {
    private final TourService tourService;

    @GetMapping("/tours/{id}")
    public String showTourDetails(@PathVariable("id") UUID id, Model model){
        model.addAttribute("tour", tourService.getTourDetails(id));
        return "tours/tour-details";
    }

}
