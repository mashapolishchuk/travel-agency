package com.epam.finaltask.controller;


import com.epam.finaltask.dto.tour.TourFilterDto;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.service.TourService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;

@Controller
@RequiredArgsConstructor
public class HomeController {


    private final TourService tourService;


    @GetMapping("/")
    public String showCatalogPage(
            @PageableDefault(size = 6, sort = "pricePerNight", direction = Sort.Direction.ASC) Pageable pageable,
            @Valid @ModelAttribute TourFilterDto tourFilterDto,
            Model model) {
        model.addAttribute("toursPage", tourService.getToursCatalog(tourFilterDto, pageable));
        model.addAttribute("countries", CountryType.values());
        model.addAttribute("tourTypes", TourType.values());
        model.addAttribute("hotelMealPlans", HotelMealPlan.values());
        model.addAttribute("hotelRatings", HotelRating.values());
        model.addAttribute("transferTypes", TransferType.values());
        return "tours/tour-list";
    }


    @GetMapping("/about-us")
    public String showAboutUsPage(Model model){
        return "tours/about-us";
    }



}
