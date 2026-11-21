package com.epam.finaltask.controller;


import com.epam.finaltask.dto.tour.TourCreateDto;
import com.epam.finaltask.dto.tour.TourManagementDto;
import com.epam.finaltask.dto.tour.TourManagementRequestDto;
import com.epam.finaltask.dto.tour.TourUpdateHotDto;
import com.epam.finaltask.dto.user.UserResponseDto;
import com.epam.finaltask.dto.voucher.VoucherFilterDto;
import com.epam.finaltask.exception.TourNotFoundException;
import com.epam.finaltask.exception.TourUpdateNotAllowedException;
import com.epam.finaltask.exception.UserBlockedException;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.model.enums.VoucherStatus;
import com.epam.finaltask.service.TourService;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/management")
public class ManagementWebController {

    private final VoucherService voucherService;
    private final TourService tourService;
    private final UserService userService;
    private final FormErrorFlash formErrorFlash;


    @GetMapping("/vouchers")
    public String showVouchersManagementPage(
            @PageableDefault(size = 6, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @Valid @ModelAttribute VoucherFilterDto voucherFilterDto, BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", bindingResult.getFieldError());return "redirect:/management/vouchers";
        }
        model.addAttribute("vouchersPage", voucherService.getAllVouchers(voucherFilterDto, pageable));
        model.addAttribute("pendingCount", voucherService.countByStatus(VoucherStatus.PENDING));
        model.addAttribute("paidCount", voucherService.countByStatus(VoucherStatus.PAID));
        return "management/vouchers";
    }

    @PatchMapping("/vouchers/{id}/status")
    public String changeStatusOfVoucher(
            @PathVariable("id") UUID id,
            @RequestParam("status") VoucherStatus voucherStatus,
            RedirectAttributes redirectAttributes
            ){
        redirectAttributes.addFlashAttribute("successMessage",
                "Статус путівки успішно змінено на " + voucherStatus.name());
        voucherService.changeVoucherStatus(id, voucherStatus);
        return "redirect:/management/vouchers";
    }



    @GetMapping("/users")
    public String showUsersManagementPage(
            @PageableDefault(size = 6, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) UserRole role,
            Model model
    ){
        Page<UserResponseDto> usersBySearch = userService.findUsersBySearchAndRole(search, role, pageable);
        model.addAttribute("usersPage", usersBySearch);
        return "management/users";
    }


    @PostMapping("/users/{id}/status")
    public String changeUserStatus(
            @PathVariable("id") UUID id,
            @RequestParam("active") boolean active,
            RedirectAttributes redirectAttributes
    ) {
        try {
            userService.changeUserStatus(id, active);
            redirectAttributes.addFlashAttribute("success", "Статус користувача оновлено");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/management/users";
    }



    @GetMapping("/tours")
    public String showToursManagementPage(
            @PageableDefault(size = 5, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(required = false) String search,
            Model model){
        Page<TourManagementDto> page = tourService.getToursForManagement(pageable);
        Sort.Order order = pageable.getSort().getOrderFor("createdAt");

        model.addAttribute("toursPage", page);
        model.addAttribute("search", search == null ? "" : search);
        model.addAttribute("sortDir", order != null ? order.getDirection().name().toLowerCase() : "desc");
        return "management/tours";
    }


    @PatchMapping("/tours/{id}")
    public String changeInfoAboutTour(
            @Valid TourManagementRequestDto tourManagementDto, BindingResult bindingResult,
            @RequestParam Map<String, String> formData,
            RedirectAttributes redirectAttributes
    ){
        if (bindingResult.hasErrors()) {
            formErrorFlash.add(redirectAttributes, bindingResult, formData,
                    "editTourForm-" + tourManagementDto.getId());
            return "redirect:/management/tours";
        }
        try {
            tourService.updateTourInfo(tourManagementDto);
            redirectAttributes.addFlashAttribute("successMessage", "Тур успішно оновлено");
        } catch (TourUpdateNotAllowedException | TourNotFoundException | UserBlockedException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/management/tours";
    }


    @PatchMapping("/tours/{id}/hot")
    public String changeTourHotStatus(
            @PathVariable("id") UUID id,
            @Valid TourUpdateHotDto tourUpdateHotDto, BindingResult bindingResult,
            @RequestParam Map<String, String> formData,
            RedirectAttributes redirectAttributes
            ){
        if (bindingResult.hasErrors()) {
            formErrorFlash.add(redirectAttributes, bindingResult, formData, "hotTourForm-" + id);
            return "redirect:/management/tours";
        }
        tourService.updateHotStatus(id, tourUpdateHotDto);
        return "redirect:/management/tours";
    }


    @PatchMapping("/tours/{id}/availability")
    public String changeAvailabilityStatus(
            @PathVariable("id") UUID id,
            @RequestParam("available") Boolean isAvailable
    ){
        tourService.updateAvailabilityStatus(id, isAvailable);
        return "redirect:/management/tours";
    }



    @GetMapping("/tours/new")
    public String showAddTourPage(Model model){
        if (!model.containsAttribute("tourCreateDto")) {
            model.addAttribute("tourCreateDto", new TourCreateDto());
        }
        return "management/add-tour";
    }



    @PostMapping("/tours/new")
    public String addTour(
            @Valid @ModelAttribute("tourCreateDto") TourCreateDto tourRequestDto, BindingResult bindingResult,
            RedirectAttributes redirectAttributes
    ){
        if (bindingResult.hasErrors()) {
            return "management/add-tour";
        }
        tourService.createTour(tourRequestDto);
        redirectAttributes.addFlashAttribute("successMessage", "You have successfully added a new tour");
        return "redirect:/management/tours";
    }








}
