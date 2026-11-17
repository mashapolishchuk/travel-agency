package com.epam.finaltask.restcontroller;


import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.service.VoucherService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/vouchers")
@RequiredArgsConstructor
public class VoucherRestController {
    private final VoucherService voucherService;

    @GetMapping("/calculate-price")
    public ResponseEntity<BigDecimal> calculateVoucherPrice(
            @Valid BookVoucherDto bookVoucherDto, BindingResult bindingResult
    ){
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().build();
        }
        BigDecimal priceForVoucher = voucherService.calculateVoucherPrice(bookVoucherDto);
        return ResponseEntity.ok(priceForVoucher);
    }

}
