package com.epam.finaltask.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ManagementWebController {



    @GetMapping("/manager/vouchers")
    public String showVouchersManagementPage(){
        return "management/vouchers";
    }

    @GetMapping("/admin/tours")
    public String showToursManagementPage(){
        return "management/tours";
    }
}
