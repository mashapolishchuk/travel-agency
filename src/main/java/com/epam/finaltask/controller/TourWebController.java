package com.epam.finaltask.controller;


import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.UUID;

@Controller
public class TourWebController {


    @GetMapping("/tours/{id}")
    public String showTourDetails(@PathVariable("id") UUID id, Model model){
        return "tours/tour-details";
    }

}
