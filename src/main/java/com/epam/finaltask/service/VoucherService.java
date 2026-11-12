package com.epam.finaltask.service;

import com.epam.finaltask.dto.VoucherResponseDto;

import java.util.List;

public interface VoucherService {

    List<VoucherResponseDto> getUserVouchers(String email);
}
