package com.epam.finaltask.service;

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
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.model.enums.VoucherStatus;
import com.epam.finaltask.repository.VoucherRepository;
import com.epam.finaltask.security.SecurityUtil;
import com.epam.finaltask.service.impl.VoucherServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VoucherServiceImplTest {

    private static final String USER_EMAIL = "traveler@example.com";
    private static final String OTHER_USER_EMAIL = "other@example.com";

    @Mock
    private VoucherRepository voucherRepository;

    @Mock
    private VoucherMapper voucherMapper;

    @Mock
    private UserService userService;

    @Mock
    private TourService tourService;

    @InjectMocks
    private VoucherServiceImpl voucherService;

    private MockedStatic<SecurityUtil> securityUtilMock;
    private User testUser;
    private Tour testTour;
    private Voucher testVoucher;
    private UUID userId;
    private UUID tourId;
    private UUID voucherId;

    @BeforeEach
    void setUp() {
        securityUtilMock = mockStatic(SecurityUtil.class);

        userId = UUID.randomUUID();
        tourId = UUID.randomUUID();
        voucherId = UUID.randomUUID();

        testUser = new User();
        testUser.setId(userId);
        testUser.setFirstName("Maria");
        testUser.setLastName("Polishchuk");
        testUser.setEmail(USER_EMAIL);
        testUser.setRole(UserRole.USER);
        testUser.setActive(true);
        testUser.setBalance(new BigDecimal("1000.00"));

        testTour = new Tour();
        testTour.setId(tourId);
        testTour.setPricePerNight(new BigDecimal("100.00"));
        testTour.setHot(false);
        testTour.setHotDiscountPercentage(null);

        testVoucher = new Voucher();
        testVoucher.setId(voucherId);
        testVoucher.setUser(testUser);
        testVoucher.setTour(testTour);
        testVoucher.setFinalPrice(new BigDecimal("400.00"));
        testVoucher.setStatus(VoucherStatus.PENDING);
    }

    @AfterEach
    void tearDown() {
        securityUtilMock.close();
    }

    // ==================== getUserVouchers ====================

    @Test
    @DisplayName("getUserVouchers: returns mapped voucher list for authenticated user")
    void getUserVouchers_whenVouchersExist_returnsMappedDtoList() {
        VoucherResponseDto responseDto = VoucherResponseDto.builder()
                .id(voucherId)
                .tourId(tourId)
                .status(VoucherStatus.PENDING)
                .finalPrice(new BigDecimal("400.00"))
                .build();

        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(voucherRepository.findAllByUserEmailOrderByCreatedAtDesc(USER_EMAIL))
                .thenReturn(List.of(testVoucher));
        when(voucherMapper.toDto(testVoucher)).thenReturn(responseDto);

        List<VoucherResponseDto> result = voucherService.getUserVouchers();

        assertThat(result).containsExactly(responseDto);
        verify(voucherRepository).findAllByUserEmailOrderByCreatedAtDesc(USER_EMAIL);
        verify(voucherMapper).toDto(testVoucher);
    }

    @Test
    @DisplayName("getUserVouchers: returns empty list when user has no vouchers")
    void getUserVouchers_whenNoVouchersFound_returnsEmptyList() {
        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(voucherRepository.findAllByUserEmailOrderByCreatedAtDesc(USER_EMAIL))
                .thenReturn(List.of());

        List<VoucherResponseDto> result = voucherService.getUserVouchers();

        assertThat(result).isEmpty();
        verify(voucherMapper, never()).toDto(any());
    }

    // ==================== createVoucher ====================

    @Test
    @DisplayName("createVoucher: reserves seats, computes regular price, sets PENDING status and saves")
    void createVoucher_whenRegularTour_createsAndSavesPendingVoucher() {
        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                2,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(8) // 3 nights -> 100 * 3 * 2 = 600.00
        );
        Voucher mappedVoucher = new Voucher();
        VoucherResponseDto expectedDto = VoucherResponseDto.builder()
                .id(voucherId)
                .tourId(tourId)
                .status(VoucherStatus.PENDING)
                .finalPrice(new BigDecimal("600.00"))
                .build();

        when(userService.getCurrentUser()).thenReturn(testUser);
        when(tourService.reserveSeats(tourId, userId, 2)).thenReturn(testTour);
        when(voucherMapper.toEntity(bookDto)).thenReturn(mappedVoucher);
        when(voucherRepository.save(mappedVoucher)).thenAnswer(invocation -> {
            Voucher v = invocation.getArgument(0);
            v.setId(voucherId);
            return v;
        });
        when(voucherMapper.toDto(mappedVoucher)).thenReturn(expectedDto);

        VoucherResponseDto result = voucherService.createVoucher(bookDto);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(mappedVoucher.getUser()).isSameAs(testUser);
        assertThat(mappedVoucher.getTour()).isSameAs(testTour);
        assertThat(mappedVoucher.getFinalPrice()).isEqualByComparingTo("600.00");
        assertThat(mappedVoucher.getStatus()).isEqualTo(VoucherStatus.PENDING);
        verify(voucherRepository).save(mappedVoucher);
    }

    @Test
    @DisplayName("createVoucher: applies hot tour discount percentage and fixed dates when tour is hot")
    void createVoucher_whenHotTourWithDiscount_appliesDiscountToFinalPrice() {
        LocalDate fixedStart = LocalDate.now().plusDays(10);
        LocalDate fixedEnd = LocalDate.now().plusDays(12);
        testTour.setHot(true);
        testTour.setHotDiscountPercentage(new BigDecimal("25")); // 25% discount
        testTour.setFixedStartDate(fixedStart);
        testTour.setFixedEndDate(fixedEnd);

        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                2,
                LocalDate.now().plusDays(1), // ignored: hot tour uses the tour's fixed dates
                LocalDate.now().plusDays(2)  // fixed stay is 2 nights -> 100 * 2 * 2 = 400 -> -25% = 300.00
        );
        Voucher mappedVoucher = new Voucher();
        VoucherResponseDto expectedDto = VoucherResponseDto.builder()
                .id(voucherId)
                .finalPrice(new BigDecimal("300.00"))
                .status(VoucherStatus.PENDING)
                .build();

        when(userService.getCurrentUser()).thenReturn(testUser);
        when(tourService.reserveSeats(tourId, userId, 2)).thenReturn(testTour);
        when(voucherMapper.toEntity(bookDto)).thenReturn(mappedVoucher);
        when(voucherRepository.save(mappedVoucher)).thenReturn(mappedVoucher);
        when(voucherMapper.toDto(mappedVoucher)).thenReturn(expectedDto);

        VoucherResponseDto result = voucherService.createVoucher(bookDto);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(bookDto.getArrivalDate()).isEqualTo(fixedStart);
        assertThat(bookDto.getEvictionDate()).isEqualTo(fixedEnd);
        assertThat(mappedVoucher.getFinalPrice()).isEqualByComparingTo("300.00");
        assertThat(mappedVoucher.getStatus()).isEqualTo(VoucherStatus.PENDING);
    }

    @Test
    @DisplayName("createVoucher: rejects a hot tour without fixed dates")
    void createVoucher_whenHotTourHasNoFixedDates_throwsTourNotAvailableException() {
        testTour.setHot(true);
        testTour.setFixedStartDate(null);
        testTour.setFixedEndDate(null);

        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                2,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3)
        );

        when(userService.getCurrentUser()).thenReturn(testUser);
        when(tourService.reserveSeats(tourId, userId, 2)).thenReturn(testTour);

        assertThatThrownBy(() -> voucherService.createVoucher(bookDto))
                .isInstanceOf(TourNotAvailableException.class)
                .hasMessage("error.business.tour.notAvailable");

        verify(voucherRepository, never()).save(any());
    }

    // ==================== changeVoucherStatus ====================

    @Test
    @DisplayName("changeVoucherStatus: updates status and returns DTO when transition is allowed")
    void changeVoucherStatus_whenValidTransition_updatesStatusAndReturnsDto() {
        testVoucher.setStatus(VoucherStatus.PENDING);
        VoucherResponseDto expectedDto = VoucherResponseDto.builder()
                .id(voucherId)
                .status(VoucherStatus.REGISTERED)
                .build();

        when(voucherRepository.findById(voucherId)).thenReturn(Optional.of(testVoucher));
        when(voucherMapper.toDto(testVoucher)).thenReturn(expectedDto);

        VoucherResponseDto result = voucherService.changeVoucherStatus(voucherId, VoucherStatus.REGISTERED);

        assertThat(testVoucher.getStatus()).isEqualTo(VoucherStatus.REGISTERED);
        assertThat(result).isEqualTo(expectedDto);
    }

    @Test
    @DisplayName("changeVoucherStatus: throws VoucherStatusChangeNotAllowedException when target status is PAID")
    void changeVoucherStatus_whenTargetStatusIsPaid_throwsExceptionImmediately() {
        assertThatThrownBy(() -> voucherService.changeVoucherStatus(voucherId, VoucherStatus.PAID))
                .isInstanceOf(VoucherStatusChangeNotAllowedException.class)
                .hasMessage("error.business.voucher.cannotSwitchToPaid");

        verify(voucherRepository, never()).findById(any());
        verify(voucherMapper, never()).toDto(any());
    }

    @Test
    @DisplayName("changeVoucherStatus: throws VoucherNotFoundException when voucher does not exist")
    void changeVoucherStatus_whenVoucherNotFound_throwsVoucherNotFoundException() {
        when(voucherRepository.findById(voucherId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voucherService.changeVoucherStatus(voucherId, VoucherStatus.CANCELED))
                .isInstanceOf(VoucherNotFoundException.class)
                .hasMessage("error.business.voucher.notFound");
    }

    @Test
    @DisplayName("changeVoucherStatus: throws VoucherStatusChangeNotAllowedException when voucher is already PAID")
    void changeVoucherStatus_whenVoucherAlreadyPaid_throwsException() {
        testVoucher.setStatus(VoucherStatus.PAID);
        when(voucherRepository.findById(voucherId)).thenReturn(Optional.of(testVoucher));

        assertThatThrownBy(() -> voucherService.changeVoucherStatus(voucherId, VoucherStatus.CANCELED))
                .isInstanceOf(VoucherStatusChangeNotAllowedException.class)
                .hasMessage("error.business.voucher.paidStatusLocked");

        assertThat(testVoucher.getStatus()).isEqualTo(VoucherStatus.PAID);
    }

    // ==================== countByStatus ====================

    @Test
    @DisplayName("countByStatus: returns count from repository for specified status")
    void countByStatus_whenVouchersMatchStatus_returnsCount() {
        when(voucherRepository.countByStatus(VoucherStatus.REGISTERED)).thenReturn(7L);

        long count = voucherService.countByStatus(VoucherStatus.REGISTERED);

        assertThat(count).isEqualTo(7L);
        verify(voucherRepository).countByStatus(VoucherStatus.REGISTERED);
    }

    @Test
    @DisplayName("countByStatus: returns zero when no vouchers have given status")
    void countByStatus_whenNoVouchersMatch_returnsZero() {
        when(voucherRepository.countByStatus(VoucherStatus.CANCELED)).thenReturn(0L);

        long count = voucherService.countByStatus(VoucherStatus.CANCELED);

        assertThat(count).isZero();
    }

    // ==================== payVoucher ====================

    @Test
    @DisplayName("payVoucher: deducts price from balance, sets status to PAID and returns DTO")
    void payVoucher_whenValidAndSufficientBalance_deductsBalanceAndMarksPaid() {
        testVoucher.setStatus(VoucherStatus.REGISTERED);
        testVoucher.setFinalPrice(new BigDecimal("350.00"));
        testUser.setBalance(new BigDecimal("1000.00"));

        VoucherResponseDto expectedDto = VoucherResponseDto.builder()
                .id(voucherId)
                .status(VoucherStatus.PAID)
                .finalPrice(new BigDecimal("350.00"))
                .build();

        when(userService.getCurrentUser()).thenReturn(testUser);
        when(voucherRepository.findByIdForUpdate(voucherId)).thenReturn(Optional.of(testVoucher));
        when(voucherMapper.toDto(testVoucher)).thenReturn(expectedDto);

        VoucherResponseDto result = voucherService.payVoucher(voucherId);

        assertThat(result).isEqualTo(expectedDto);
        assertThat(testUser.getBalance()).isEqualByComparingTo("650.00");
        assertThat(testVoucher.getStatus()).isEqualTo(VoucherStatus.PAID);
    }

    @Test
    @DisplayName("payVoucher: throws VoucherAccessDeniedException when voucher belongs to another user")
    void payVoucher_whenUserIsNotOwner_throwsVoucherAccessDeniedException() {
        User anotherUser = new User();
        anotherUser.setEmail(OTHER_USER_EMAIL);
        testVoucher.setUser(anotherUser);
        testVoucher.setStatus(VoucherStatus.REGISTERED);

//        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(voucherRepository.findByIdForUpdate(voucherId)).thenReturn(Optional.of(testVoucher));

        assertThatThrownBy(() -> voucherService.payVoucher(voucherId))
                .isInstanceOf(VoucherAccessDeniedException.class)
                .hasMessage("error.business.voucher.notOwner");

        assertThat(testUser.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(testVoucher.getStatus()).isEqualTo(VoucherStatus.REGISTERED);
    }

    @Test
    @DisplayName("payVoucher: throws VoucherStatusChangeNotAllowedException when voucher is not REGISTERED")
    void payVoucher_whenVoucherStatusNotRegistered_throwsException() {
        testVoucher.setStatus(VoucherStatus.PENDING);

//        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(voucherRepository.findByIdForUpdate(voucherId)).thenReturn(Optional.of(testVoucher));

        assertThatThrownBy(() -> voucherService.payVoucher(voucherId))
                .isInstanceOf(VoucherStatusChangeNotAllowedException.class)
                .hasMessage("error.business.voucher.notPayable");

        assertThat(testUser.getBalance()).isEqualByComparingTo("1000.00");
    }

    @Test
    @DisplayName("payVoucher: throws InsufficientBalanceException when user balance is less than price")
    void payVoucher_whenInsufficientBalance_throwsInsufficientBalanceException() {
        testVoucher.setStatus(VoucherStatus.REGISTERED);
        testVoucher.setFinalPrice(new BigDecimal("1500.00"));
        testUser.setBalance(new BigDecimal("1000.00"));

//        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(voucherRepository.findByIdForUpdate(voucherId)).thenReturn(Optional.of(testVoucher));

        assertThatThrownBy(() -> voucherService.payVoucher(voucherId))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("error.business.voucher.insufficientBalance");

        assertThat(testUser.getBalance()).isEqualByComparingTo("1000.00");
        assertThat(testVoucher.getStatus()).isEqualTo(VoucherStatus.REGISTERED);
    }

    @Test
    @DisplayName("payVoucher: throws VoucherNotFoundException when voucher does not exist")
    void payVoucher_whenVoucherNotFound_throwsVoucherNotFoundException() {
//        securityUtilMock.when(SecurityUtil::getCurrentUserEmail).thenReturn(USER_EMAIL);
        when(userService.getCurrentUser()).thenReturn(testUser);
        when(voucherRepository.findByIdForUpdate(voucherId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> voucherService.payVoucher(voucherId))
                .isInstanceOf(VoucherNotFoundException.class)
                .hasMessage("error.business.voucher.notFound");
    }

    // ==================== hasCompletedPaidVoucher ====================

    @Test
    @DisplayName("hasCompletedPaidVoucher: returns true when user has completed paid voucher for tour")
    void hasCompletedPaidVoucher_whenEligibleVoucherExists_returnsTrue() {
        when(voucherRepository.hasVoucherForLeavingReview(
                eq(USER_EMAIL), eq(tourId), eq(VoucherStatus.PAID), any(LocalDate.class)))
                .thenReturn(true);

        boolean result = voucherService.hasCompletedPaidVoucher(USER_EMAIL, tourId);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("hasCompletedPaidVoucher: returns false when no completed paid voucher exists")
    void hasCompletedPaidVoucher_whenNoEligibleVoucher_returnsFalse() {
        when(voucherRepository.hasVoucherForLeavingReview(
                eq(USER_EMAIL), eq(tourId), eq(VoucherStatus.PAID), any(LocalDate.class)))
                .thenReturn(false);

        boolean result = voucherService.hasCompletedPaidVoucher(USER_EMAIL, tourId);

        assertThat(result).isFalse();
    }

    // ==================== calculateVoucherPrice ====================

    @Test
    @DisplayName("calculateVoucherPrice: computes base price for non-hot tour")
    void calculateVoucherPrice_whenTourIsNotHot_returnsRegularPrice() {
        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                3,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(5) // 4 nights -> 100 * 4 * 3 = 1200.00
        );
        when(tourService.getTourById(tourId)).thenReturn(testTour);

        BigDecimal price = voucherService.calculateVoucherPrice(bookDto);

        assertThat(price).isEqualByComparingTo("1200.00");
    }

    @Test
    @DisplayName("calculateVoucherPrice: applies discount and fixed dates when tour is hot")
    void calculateVoucherPrice_whenTourIsHotWithDiscount_returnsDiscountedPrice() {
        LocalDate fixedStart = LocalDate.now().plusDays(1);
        LocalDate fixedEnd = LocalDate.now().plusDays(6);
        testTour.setHot(true);
        testTour.setHotDiscountPercentage(new BigDecimal("15")); // 15% discount
        testTour.setFixedStartDate(fixedStart);
        testTour.setFixedEndDate(fixedEnd);
        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                2,
                LocalDate.now().plusDays(20), // ignored: hot tour uses the tour's fixed dates
                LocalDate.now().plusDays(21)  // fixed stay is 5 nights -> 100 * 5 * 2 = 1000 -> -15% = 850.00
        );
        when(tourService.getTourById(tourId)).thenReturn(testTour);

        BigDecimal price = voucherService.calculateVoucherPrice(bookDto);

        assertThat(price).isEqualByComparingTo("850.00");
        assertThat(bookDto.getArrivalDate()).isEqualTo(fixedStart);
        assertThat(bookDto.getEvictionDate()).isEqualTo(fixedEnd);
    }

    @Test
    @DisplayName("calculateVoucherPrice: returns regular price when tour is hot but discount is null")
    void calculateVoucherPrice_whenTourIsHotWithNullDiscount_returnsRegularPrice() {
        LocalDate fixedStart = LocalDate.now().plusDays(2);
        LocalDate fixedEnd = LocalDate.now().plusDays(4);
        testTour.setHot(true);
        testTour.setHotDiscountPercentage(null);
        testTour.setFixedStartDate(fixedStart);
        testTour.setFixedEndDate(fixedEnd);
        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                1,
                LocalDate.now().plusDays(20), // ignored: hot tour uses the tour's fixed dates
                LocalDate.now().plusDays(21)  // fixed stay is 2 nights -> 100 * 2 * 1 = 200.00
        );
        when(tourService.getTourById(tourId)).thenReturn(testTour);

        BigDecimal price = voucherService.calculateVoucherPrice(bookDto);

        assertThat(price).isEqualByComparingTo("200.00");
        assertThat(bookDto.getArrivalDate()).isEqualTo(fixedStart);
        assertThat(bookDto.getEvictionDate()).isEqualTo(fixedEnd);
    }

    @Test
    @DisplayName("calculateVoucherPrice: rejects a hot tour without fixed dates")
    void calculateVoucherPrice_whenHotTourHasNoFixedDates_throwsTourNotAvailableException() {
        testTour.setHot(true);
        testTour.setFixedStartDate(null);
        testTour.setFixedEndDate(null);
        BookVoucherDto bookDto = new BookVoucherDto(
                tourId,
                1,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3)
        );
        when(tourService.getTourById(tourId)).thenReturn(testTour);

        assertThatThrownBy(() -> voucherService.calculateVoucherPrice(bookDto))
                .isInstanceOf(TourNotAvailableException.class)
                .hasMessage("error.business.tour.notAvailable");
    }

    // ==================== getAllVouchers ====================

    @Test
    @DisplayName("getAllVouchers: preserves valid createdAt sort and maps page to AdminVoucherDto")
    void getAllVouchers_whenSortedByCreatedAt_preservesSortAndMapsPage() {
        VoucherFilterDto filter = new VoucherFilterDto(VoucherStatus.PENDING);
        Pageable inputPageable = PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "createdAt"));
        AdminVoucherDto adminDto = AdminVoucherDto.builder()
                .id(voucherId)
                .userEmail(USER_EMAIL)
                .status(VoucherStatus.PENDING)
                .build();

        when(voucherRepository.findAll(ArgumentMatchers.<Specification<Voucher>>any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(testVoucher)));
        when(voucherMapper.toAdminDto(testVoucher)).thenReturn(adminDto);

        Page<AdminVoucherDto> result = voucherService.getAllVouchers(filter, inputPageable);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(voucherRepository).findAll(ArgumentMatchers.<Specification<Voucher>>any(), pageableCaptor.capture());

        Pageable usedPageable = pageableCaptor.getValue();
        assertThat(usedPageable.getSort().getOrderFor("createdAt")).isNotNull();
        assertThat(usedPageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.ASC);
        assertThat(result.getContent()).containsExactly(adminDto);
    }

    @Test
    @DisplayName("getAllVouchers: falls back to DESC createdAt sort when unsupported sort property is passed")
    void getAllVouchers_whenUnsupportedSortProperty_defaultsToCreatedAtDesc() {
        VoucherFilterDto filter = new VoucherFilterDto(null);
        Pageable inputPageable = PageRequest.of(1, 20, Sort.by(Sort.Direction.ASC, "finalPrice"));

        when(voucherRepository.findAll(ArgumentMatchers.<Specification<Voucher>>any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        Page<AdminVoucherDto> result = voucherService.getAllVouchers(filter, inputPageable);

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(voucherRepository).findAll(ArgumentMatchers.<Specification<Voucher>>any(), pageableCaptor.capture());

        Pageable usedPageable = pageableCaptor.getValue();
        assertThat(usedPageable.getPageNumber()).isEqualTo(1);
        assertThat(usedPageable.getPageSize()).isEqualTo(20);
        assertThat(usedPageable.getSort().getOrderFor("createdAt")).isNotNull();
        assertThat(usedPageable.getSort().getOrderFor("createdAt").getDirection()).isEqualTo(Sort.Direction.DESC);
        assertThat(usedPageable.getSort().getOrderFor("finalPrice")).isNull();
        assertThat(result).isEmpty();
        verify(voucherMapper, never()).toAdminDto(any());
    }
}