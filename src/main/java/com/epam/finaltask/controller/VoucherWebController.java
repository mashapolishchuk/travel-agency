package com.epam.finaltask.controller;


import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
@RequestMapping("/vouchers")
public class VoucherWebController {
    private final VoucherService voucherService;
    private final FormErrorFlash formErrorFlash;

    @PostMapping("/book")
    public String bookTour(@Valid @ModelAttribute BookVoucherDto bookVoucherDto, BindingResult bindingResult,
                           @RequestParam Map<String, String> formData,
                           RedirectAttributes redirectAttributes){
        if (bindingResult.hasErrors()){
            formErrorFlash.add(redirectAttributes, bindingResult, formData, "bookingForm");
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
                                RedirectAttributes redirectAttributes
    ){
        try {
            voucherService.payVoucher(id);
            redirectAttributes.addFlashAttribute("successMessage", "Ваучер успішно оплачено!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/my-vouchers";
    }


}
