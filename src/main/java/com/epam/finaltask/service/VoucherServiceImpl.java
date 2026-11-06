package com.epam.finaltask.service;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import com.epam.finaltask.repository.VoucherRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;

    public VoucherServiceImpl(VoucherRepository voucherRepository, VoucherMapper voucherMapper) {
        this.voucherRepository = voucherRepository;
        this.voucherMapper = voucherMapper;
    }


    @Transactional
    public List<VoucherDTO> getAllVouchers(){
        List<Voucher> vouchers = voucherRepository.findAll();
        List<VoucherDTO> voucherDTOS = new ArrayList<>();
        for(Voucher voucher : vouchers){
            voucherDTOS.add(voucherMapper.toVoucherDTO(voucher));
        }
        return voucherDTOS;
    }


    @Transactional
    public List<VoucherDTO> getVouchersByUser_Id(String userId){
        List<Voucher> vouchers = voucherRepository.findAllByUser_Id(UUID.fromString(userId));
        List<VoucherDTO> voucherDTOS = new ArrayList<>();
        for(Voucher voucher : vouchers){
            voucherDTOS.add(voucherMapper.toVoucherDTO(voucher));
        }
        return voucherDTOS;
    }


    @Transactional
    public VoucherDTO create(VoucherDTO voucherDTO){
        Voucher voucher = voucherMapper.toVoucher(voucherDTO);
        Voucher newVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(newVoucher);
    }

    @Transactional
    public VoucherDTO update(String id, VoucherDTO voucherDTO){
        Voucher voucher = voucherRepository.findById(UUID.fromString(id))
                .orElseThrow(()-> new RuntimeException("Didnt find the voucher in DB"));
        voucher.updateFromDto(voucherDTO);
        Voucher savedVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }

    @Override
    public VoucherDTO changeHotStatus(String id, VoucherDTO voucherDTO) {
        Voucher voucher = voucherRepository.findById(UUID.fromString(id))
                .orElseThrow(()-> new RuntimeException("Didnt find the voucher in DB"));
        voucher.updateFromDto(voucherDTO);
        Voucher savedVoucher = voucherRepository.save(voucher);
        return voucherMapper.toVoucherDTO(savedVoucher);
    }


    @Override
    public VoucherDTO order(String id, String userId) {
        return null;
    }



    @Override
    public void delete(String voucherId) {

    }

    @Override
    public List<VoucherDTO> findAllByUserId(String userId) {
        return List.of();
    }

    @Override
    public List<VoucherDTO> findAllByTourType(TourType tourType) {
        return List.of();
    }

    @Override
    public List<VoucherDTO> findAllByTransferType(String transferType) {
        return List.of();
    }

    @Override
    public List<VoucherDTO> findAllByPrice(Double price) {
        return List.of();
    }

    @Override
    public List<VoucherDTO> findAllByHotelType(HotelType hotelType) {
        return List.of();
    }

    @Override
    public List<VoucherDTO> findAll() {
        return List.of();
    }
}