package com.epam.finaltask.controller;


import com.epam.finaltask.dto.BookVoucherDto;
import com.epam.finaltask.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/vouchers")
public class VoucherWebController {
    private final VoucherService voucherService;

    @PostMapping("/book")
    public String bookTour(@Valid @ModelAttribute BookVoucherDto bookVoucherDto, BindingResult bindingResult,
                           RedirectAttributes redirectAttributes, ModelMap modelMap){
        //TODO: update this api to firstly show confirmation modal window with
        if (bindingResult.hasErrors()){
            modelMap.addAttribute("error", "Перевірте дані форми");
            return "redirect:/tours/" + bookVoucherDto.getTourId();
        }
        try {
            voucherService.createVoucher(bookVoucherDto);
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/tours/" + bookVoucherDto.getTourId();
        }
        return "redirect:/my-vouchers";
    }


    @PatchMapping("/{id}/pay")
    public String payForVoucher(@PathVariable("id") UUID id,
                                RedirectAttributes redirectAttributes){
        try {
            voucherService.payVoucher(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ваучер успішно оплачено!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/my-vouchers";
    }


}
