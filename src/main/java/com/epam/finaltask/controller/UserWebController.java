package com.epam.finaltask.controller;


import com.epam.finaltask.dto.voucher.VoucherResponseDto;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class UserWebController {

    private final UserService userService;
    private final VoucherService voucherService;


    @GetMapping("/my-vouchers")
    public String showMyVouchersPage(Model model){
        List<VoucherResponseDto> vouchers = voucherService.getUserVouchers();
        model.addAttribute("vouchers", vouchers);
        return "vouchers/my-vouchers";
    }


}
