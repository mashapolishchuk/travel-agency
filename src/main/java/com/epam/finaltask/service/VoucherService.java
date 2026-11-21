package com.epam.finaltask.service;

import com.epam.finaltask.dto.voucher.AdminVoucherDto;
import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.dto.voucher.VoucherFilterDto;
import com.epam.finaltask.dto.voucher.VoucherResponseDto;
import com.epam.finaltask.model.enums.VoucherStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface VoucherService {

    List<VoucherResponseDto> getUserVouchers();
    VoucherResponseDto createVoucher(BookVoucherDto bookVoucherDto);
    VoucherResponseDto changeVoucherStatus(UUID idOfVoucher, VoucherStatus voucherStatus);
    Page<AdminVoucherDto> getAllVouchers(VoucherFilterDto voucherFilterDto, Pageable pageable);
    long countByStatus(VoucherStatus status);
    VoucherResponseDto payVoucher(UUID voucherId);


    //TODO: Pagination for vouchers for management
//    Page<VoucherResponseDto> getVouchersForManagement( filter, Pageable pageable);

    boolean hasCompletedPaidVoucher(String email, UUID idOfTour);


    BigDecimal calculateVoucherPrice(BookVoucherDto voucherDto);

}
