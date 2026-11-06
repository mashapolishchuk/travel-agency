package com.epam.finaltask  .mapper;

import com.epam.finaltask.dto.VoucherDTO;
import com.epam.finaltask.model.HotelType;
import com.epam.finaltask.model.TourType;
import com.epam.finaltask.model.TransferType;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.VoucherStatus;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class VoucherMapperImpl implements VoucherMapper{
    @Override
    public Voucher toVoucher(VoucherDTO voucherDTO) {
        Voucher voucher = new Voucher();
        voucher.setId(voucherDTO.getId() != null ? voucherDTO.getId() : UUID.randomUUID());
        voucher.setTitle(voucherDTO.getTitle());
        voucher.setDescription(voucherDTO.getDescription());
        voucher.setPrice(voucherDTO.getPrice());
        voucher.setTourType(TourType.valueOf(voucherDTO.getTourType()));
        voucher.setTransferType(TransferType.valueOf(voucherDTO.getTransferType()));
        voucher.setHotelType(HotelType.valueOf(voucherDTO.getHotelType()));
        voucher.setStatus(VoucherStatus.valueOf(voucherDTO.getStatus()));
        voucher.setArrivalDate(voucherDTO.getArrivalDate());
        voucher.setEvictionDate(voucherDTO.getEvictionDate());
        voucher.setUserId(voucherDTO.getUserId());
        voucher.setIsHot(voucherDTO.getIsHot());
        return voucher;
    }



    @Override
    public VoucherDTO toVoucherDTO(Voucher voucher) {
        if (voucher == null) {
            return null;
        }
        VoucherDTO voucherDTO = new VoucherDTO();
        voucherDTO.setId(voucher.getId());
        voucherDTO.setTitle(voucher.getTitle());
        voucherDTO.setDescription(voucher.getDescription());
        voucherDTO.setPrice(voucher.getPrice());
        voucherDTO.setTourType(voucher.getTourType() != null ? voucher.getTourType().name() : null);
        voucherDTO.setTransferType(voucher.getTransferType() != null ? voucher.getTransferType().name() : null);
        voucherDTO.setHotelType(voucher.getHotelType() != null ? voucher.getHotelType().name() : null);
        voucherDTO.setStatus(voucher.getStatus() != null ? voucher.getStatus().name() : null);

        voucherDTO.setArrivalDate(voucher.getArrivalDate());
        voucherDTO.setEvictionDate(voucher.getEvictionDate());
        voucherDTO.setUserId(voucher.getUserId());
        voucherDTO.setIsHot(voucher.getIsHot());

        return voucherDTO;
    }
}
