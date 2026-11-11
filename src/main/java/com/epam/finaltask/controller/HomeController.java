package com.epam.finaltask.controller;


import com.epam.finaltask.dto.TourFilterDto;
import com.epam.finaltask.dto.TourResponseDto;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.service.TourService;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HomeController {


    private final TourService tourService;

    public HomeController(TourService tourService) {
        this.tourService = tourService;
    }

// TODO: replace custom pagination parameters with pageable
    @GetMapping("/")
    public String showCatalogPage(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size,
            @RequestParam(defaultValue = "pricePerNight,asc") String sort,
            TourFilterDto tourFilterDto,
            Model model){

        Page<TourResponseDto> responseDtoPage = tourService.getToursCatalog(tourFilterDto, page, size, sort);

        model.addAttribute("toursPage", responseDtoPage);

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
