package com.epam.finaltask.controller;


import com.epam.finaltask.config.MessageResolver;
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
    private final MessageResolver messages;

    @PostMapping("/book")
    public String bookTour(@Valid @ModelAttribute BookVoucherDto bookVoucherDto, BindingResult bindingResult,
                           @RequestParam Map<String, String> formData,
                           RedirectAttributes redirectAttributes){
        if (bindingResult.hasErrors()){
            formErrorFlash.add(redirectAttributes, bindingResult, formData, "bookingForm");
            return "redirect:/tours/" + bookVoucherDto.getTourId();
        }
        voucherService.createVoucher(bookVoucherDto);
        return "redirect:/my-vouchers";
    }


    @PatchMapping("/{id}/pay")
    public String payForVoucher(@PathVariable("id") UUID id,
                                RedirectAttributes redirectAttributes
    ){
        voucherService.payVoucher(id);
        redirectAttributes.addFlashAttribute("successMessage", messages.get("flash.voucher.paid"));
        return "redirect:/my-vouchers";
    }


}
