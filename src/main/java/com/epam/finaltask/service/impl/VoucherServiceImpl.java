package com.epam.finaltask.service.impl;

import com.epam.finaltask.dto.voucher.AdminVoucherDto;
import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.dto.voucher.VoucherFilterDto;
import com.epam.finaltask.dto.voucher.VoucherResponseDto;
import com.epam.finaltask.exception.business.InsufficientBalanceException;
import com.epam.finaltask.exception.business.TourNotAvailableException;
import com.epam.finaltask.exception.business.VoucherAccessDeniedException;
import com.epam.finaltask.exception.business.VoucherNotFoundException;
import com.epam.finaltask.exception.business.VoucherStatusChangeNotAllowedException;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.enums.VoucherStatus;
import com.epam.finaltask.repository.VoucherRepository;
import com.epam.finaltask.repository.specification.VoucherSpecification;
import com.epam.finaltask.security.SecurityUtil;
import com.epam.finaltask.service.TourService;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;


@Slf4j
@Service
@RequiredArgsConstructor
public class VoucherServiceImpl implements VoucherService {

    private final VoucherRepository voucherRepository;
    private final VoucherMapper voucherMapper;
    private final UserService userService;
    private final TourService tourService;


    @Override
    @PreAuthorize("hasAuthority('voucher:read_own')")
    @Transactional(readOnly = true)
    public List<VoucherResponseDto> getUserVouchers(){
        String emailOfUser = SecurityUtil.getCurrentUserEmail();
        return voucherRepository.findAllByUserEmailOrderByCreatedAtDesc(emailOfUser).stream()
                .map(voucherMapper::toDto)
                .toList();
    }


    @Override
    @PreAuthorize("hasAuthority('voucher:create')")
    @Transactional
    public VoucherResponseDto createVoucher(BookVoucherDto voucherDto){
        User user = userService.getCurrentUser();
        Tour tour = tourService.reserveSeats(voucherDto.getTourId(), user.getId(), voucherDto.getAmountOfPeople());
        applyEffectiveDates(voucherDto, tour);
        BigDecimal finalPrice = computeVoucherPrice(voucherDto, tour);
        Voucher voucher = voucherMapper.toEntity(voucherDto);
        voucher.setUser(user);
        voucher.setTour(tour);
        voucher.setFinalPrice(finalPrice);
        voucher.setStatus(VoucherStatus.PENDING);
        Voucher savedVoucher = voucherRepository.save(voucher);
        log.info("Voucher created: voucherId={}, tourId={}, userId={}, people={}, price={}, status={}",
                savedVoucher.getId(), tour.getId(), user.getId(), voucherDto.getAmountOfPeople(),
                savedVoucher.getFinalPrice(), savedVoucher.getStatus());
        return voucherMapper.toDto(savedVoucher);
    }

    @Override
    @PreAuthorize("hasAuthority('voucher:change_voucher_status')")
    @Transactional
    public VoucherResponseDto changeVoucherStatus(UUID idOfVoucher, VoucherStatus voucherStatus) {
        if (voucherStatus.equals(VoucherStatus.PAID)) {
            throw new VoucherStatusChangeNotAllowedException("error.business.voucher.cannotSwitchToPaid");
        }
        Voucher voucher = voucherRepository.findById(idOfVoucher)
                .orElseThrow(() -> new VoucherNotFoundException("error.business.voucher.notFound"));
        if (voucher.getStatus() == VoucherStatus.PAID) {
            throw new VoucherStatusChangeNotAllowedException("error.business.voucher.paidStatusLocked");
        }
        VoucherStatus oldStatus = voucher.getStatus();
        voucher.setStatus(voucherStatus);
        log.info("Voucher status changed: voucherId={}, {} -> {}", idOfVoucher, oldStatus, voucherStatus);
        return voucherMapper.toDto(voucher);
    }

    @Override
    @Transactional(readOnly = true)
    public long countByStatus(VoucherStatus status) {
        return voucherRepository.countByStatus(status);
    }

    @Override
    @PreAuthorize("hasAuthority('voucher:pay_for_voucher')")
    @Transactional
    public VoucherResponseDto payVoucher(UUID voucherId) {
        User user = userService.getCurrentUser();
        Voucher voucher = voucherRepository.findByIdForUpdate(voucherId)
                .orElseThrow(() -> new VoucherNotFoundException("error.business.voucher.notFound"));

        if (!voucher.getUser().getEmail().equals(user.getEmail())) {
            throw new VoucherAccessDeniedException("error.business.voucher.notOwner");
        }
        if (voucher.getStatus() != VoucherStatus.REGISTERED) {
            throw new VoucherStatusChangeNotAllowedException("error.business.voucher.notPayable");
        }

        if (user.getBalance().compareTo(voucher.getFinalPrice()) < 0){
            throw new InsufficientBalanceException("error.business.voucher.insufficientBalance");
        }
        user.setBalance(user.getBalance().subtract(voucher.getFinalPrice()));
        voucher.setStatus(VoucherStatus.PAID);
        log.info("Voucher paid: voucherId={}, userId={}, amount={}, remainingBalance={}",
                voucherId, user.getId(), voucher.getFinalPrice(), user.getBalance());

        return voucherMapper.toDto(voucher);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasCompletedPaidVoucher(String email, UUID tourId) {
        return voucherRepository.hasVoucherForLeavingReview(email, tourId, VoucherStatus.PAID, LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateVoucherPrice(BookVoucherDto voucherDto) {
        Tour tour = tourService.getTourById(voucherDto.getTourId());
        applyEffectiveDates(voucherDto, tour);
        return computeVoucherPrice(voucherDto, tour);
    }


    private static void applyEffectiveDates(BookVoucherDto voucherDto, Tour tour) {
        if (!tour.isHot()) {
            return;
        }
        if (tour.getFixedStartDate() == null || tour.getFixedEndDate() == null) {
            throw new TourNotAvailableException("error.business.tour.notAvailable");
        }
        voucherDto.setArrivalDate(tour.getFixedStartDate());
        voucherDto.setEvictionDate(tour.getFixedEndDate());
    }


    private static BigDecimal computeVoucherPrice(BookVoucherDto voucherDto, Tour tour) {
        long nights = ChronoUnit.DAYS.between(voucherDto.getArrivalDate(), voucherDto.getEvictionDate());
        BigDecimal finalPrice = tour.getPricePerNight()
                .multiply(BigDecimal.valueOf(nights))
                .multiply(BigDecimal.valueOf(voucherDto.getAmountOfPeople()));

        if (tour.isHot() && tour.getHotDiscountPercentage() != null){
            BigDecimal factor = BigDecimal.ONE.subtract(tour.getHotDiscountPercentage().movePointLeft(2));
            finalPrice = finalPrice.multiply(factor);

        }
        return finalPrice;
    }

    @Override
    @PreAuthorize("hasAuthority('voucher:read_all')")
    @Transactional(readOnly = true)
    public Page<AdminVoucherDto> getAllVouchers(VoucherFilterDto voucherFilterDto, Pageable pageable) {
        Sort sort = Sort.by(pageable.getSort().stream()
                        .filter(order -> order.getProperty().equals("createdAt"))
                        .toList());
        if (sort.isUnsorted()) sort = Sort.by(Sort.Direction.DESC, "createdAt");
        Pageable safe = PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                sort);
        return voucherRepository.findAll(VoucherSpecification.withFilter(voucherFilterDto), safe)
                .map(voucherMapper::toAdminDto);
    }
}
