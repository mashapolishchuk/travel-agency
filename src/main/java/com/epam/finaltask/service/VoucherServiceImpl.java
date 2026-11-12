package com.epam.finaltask.service;

import com.epam.finaltask.dto.BookVoucherDto;
import com.epam.finaltask.dto.VoucherResponseDto;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.repository.VoucherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;


    @Override
    @Transactional(readOnly = true)
    public List<VoucherResponseDto> getUserVouchers(String email){
        return voucherRepository.findAllByUserEmailOrderByCreatedAtDesc(email).stream()
                .map(voucherMapper::toDto)
                .toList();
    }


    public void createVoucher(BookVoucherDto voucherDto){


    }


}
