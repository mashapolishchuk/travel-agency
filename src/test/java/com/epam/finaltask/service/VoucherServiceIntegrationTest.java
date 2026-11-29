package com.epam.finaltask.service;

import com.epam.finaltask.dto.voucher.BookVoucherDto;
import com.epam.finaltask.dto.voucher.VoucherResponseDto;
import com.epam.finaltask.exception.business.InsufficientBalanceException;
import com.epam.finaltask.exception.business.VoucherAccessDeniedException;
import com.epam.finaltask.exception.business.VoucherNotFoundException;
import com.epam.finaltask.exception.business.VoucherStatusChangeNotAllowedException;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.User;
import com.epam.finaltask.model.Voucher;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.model.enums.VoucherStatus;
import com.epam.finaltask.repository.TourRepository;
import com.epam.finaltask.repository.UserRepository;
import com.epam.finaltask.repository.VoucherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class VoucherServiceIntegrationTest {

    @Autowired
    private VoucherService voucherService;

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private TourRepository tourRepository;

    @Autowired
    private UserRepository userRepository;

    private User client;
    private Tour regularTour;

    @BeforeEach
    void setUp() {
        voucherRepository.deleteAll();
        tourRepository.deleteAll();
        userRepository.deleteAll();

        client = saveUser("client@example.com", "Іван", "Коваленко", new BigDecimal("10000.00"));
        regularTour = saveTour("Відпочинок у Карпатах", new BigDecimal("1000.00"), 10, false, null, null, null);
    }

    @Test
    @DisplayName("Створення ваучера на звичайний тур: розраховує ціну, резервує місця та зберігає статус PENDING")
    @WithMockUser(username = "client@example.com", authorities = "voucher:create")
    void createVoucher_regularTour_createsPendingVoucherAndReservesSeats() {
        LocalDate arrival = LocalDate.now().plusDays(10);
        LocalDate eviction = LocalDate.now().plusDays(13); // 3 ночі
        BookVoucherDto request = new BookVoucherDto(regularTour.getId(), 2, arrival, eviction);

        VoucherResponseDto response = voucherService.createVoucher(request);

        // Перевірка DTO-відповіді
        assertThat(response.getId()).isNotNull();
        assertThat(response.getTourId()).isEqualTo(regularTour.getId());
        assertThat(response.getStatus()).isEqualTo(VoucherStatus.PENDING);
        assertThat(response.getFinalPrice()).isEqualByComparingTo("6000.00"); // 3 ночі * 1000 * 2 особи
        assertThat(response.getCreatedAt()).isNotNull(); // Перевірка роботи @EnableJpaAuditing

        // Перевірка стану в H2: кількість вільних місць у турі зменшилась з 10 до 8
        Tour updatedTour = tourRepository.findById(regularTour.getId()).orElseThrow();
        assertThat(updatedTour.getMaxAmountOfPeople()).isEqualTo(8);
        assertThat(voucherRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Створення ваучера на гарячий тур: підставляє фіксовані дати туру та застосовує знижку")
    @WithMockUser(username = "client@example.com", authorities = "voucher:create")
    void createVoucher_hotTour_appliesFixedDatesAndDiscount() {
        LocalDate fixedStart = LocalDate.now().plusDays(5);
        LocalDate fixedEnd = LocalDate.now().plusDays(9); // 4 ночі
        Tour hotTour = saveTour(
                "Гарячий тур до Єгипту",
                new BigDecimal("1000.00"),
                5,
                true,
                fixedStart,
                fixedEnd,
                new BigDecimal("20") // знижка 20%
        );

        // Передаємо інші дати в DTO, щоб перевірити їх перезапис фіксованими датами туру
        BookVoucherDto request = new BookVoucherDto(
                hotTour.getId(),
                1,
                LocalDate.now().plusDays(20),
                LocalDate.now().plusDays(22)
        );

        VoucherResponseDto response = voucherService.createVoucher(request);

        // 4 ночі * 1000 * 1 особа = 4000; мінус 20% = 3200.00
        assertThat(response.getFinalPrice()).isEqualByComparingTo("3200.00");
        assertThat(response.getArrivalDate()).isEqualTo(fixedStart);
        assertThat(response.getEvictionDate()).isEqualTo(fixedEnd);
    }

    @Test
    @DisplayName("Зміна статусу менеджером: переводить у REGISTERED, але блокує прямий перехід у PAID")
    @WithMockUser(username = "manager@example.com", authorities = "voucher:change_voucher_status")
    void changeVoucherStatus_validAndInvalidTransitions() {
        Voucher voucher = saveVoucher(client, regularTour, VoucherStatus.PENDING, new BigDecimal("3000.00"),
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(8));

        VoucherResponseDto updated = voucherService.changeVoucherStatus(voucher.getId(), VoucherStatus.REGISTERED);
        assertThat(updated.getStatus()).isEqualTo(VoucherStatus.REGISTERED);

        // Пряма зміна статусу на PAID заборонена бізнес-логікою
        assertThatThrownBy(() -> voucherService.changeVoucherStatus(voucher.getId(), VoucherStatus.PAID))
                .isInstanceOf(VoucherStatusChangeNotAllowedException.class)
                .hasMessage("error.business.voucher.cannotSwitchToPaid");
    }

    @Test
    @DisplayName("Зміна статусу для неіснуючого ваучера кидає VoucherNotFoundException")
    @WithMockUser(username = "manager@example.com", authorities = "voucher:change_voucher_status")
    void changeVoucherStatus_nonExistentId_throwsNotFound() {
        UUID randomId = UUID.randomUUID();

        assertThatThrownBy(() -> voucherService.changeVoucherStatus(randomId, VoucherStatus.CANCELED))
                .isInstanceOf(VoucherNotFoundException.class);
    }

    @Test
    @DisplayName("Оплата ваучера: списує кошти з балансу користувача та переводить у PAID")
    @WithMockUser(username = "client@example.com", authorities = "voucher:pay_for_voucher")
    void payVoucher_registeredAndSufficientBalance_succeeds() {
        Voucher voucher = saveVoucher(client, regularTour, VoucherStatus.REGISTERED, new BigDecimal("3500.00"),
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(8));

        VoucherResponseDto paidDto = voucherService.payVoucher(voucher.getId());

        assertThat(paidDto.getStatus()).isEqualTo(VoucherStatus.PAID);

        // Перевіряємо списання коштів у БД: 10000.00 - 3500.00 = 6500.00
        User updatedClient = userRepository.findById(client.getId()).orElseThrow();
        assertThat(updatedClient.getBalance()).isEqualByComparingTo("6500.00");
    }

    @Test
    @DisplayName("Оплата ваучера: кидає InsufficientBalanceException при нестачі коштів")
    @WithMockUser(username = "client@example.com", authorities = "voucher:pay_for_voucher")
    void payVoucher_insufficientBalance_throwsExceptionAndKeepsState() {
        Voucher expensiveVoucher = saveVoucher(client, regularTour, VoucherStatus.REGISTERED, new BigDecimal("15000.00"),
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(10));

        assertThatThrownBy(() -> voucherService.payVoucher(expensiveVoucher.getId()))
                .isInstanceOf(InsufficientBalanceException.class)
                .hasMessage("error.business.voucher.insufficientBalance");

        // Перевіряємо відкат транзакції: статус і баланс не змінились
        Voucher unchangedVoucher = voucherRepository.findById(expensiveVoucher.getId()).orElseThrow();
        User unchangedClient = userRepository.findById(client.getId()).orElseThrow();
        assertThat(unchangedVoucher.getStatus()).isEqualTo(VoucherStatus.REGISTERED);
        assertThat(unchangedClient.getBalance()).isEqualByComparingTo("10000.00");
    }

    @Test
    @DisplayName("Оплата чужого ваучера: кидає VoucherAccessDeniedException")
    @WithMockUser(username = "other@example.com", authorities = "voucher:pay_for_voucher")
    void payVoucher_notOwner_throwsAccessDenied() {
        saveUser("other@example.com", "Олена", "Петренко", new BigDecimal("20000.00"));
        Voucher clientVoucher = saveVoucher(client, regularTour, VoucherStatus.REGISTERED, new BigDecimal("2000.00"),
                LocalDate.now().plusDays(5), LocalDate.now().plusDays(7));

        assertThatThrownBy(() -> voucherService.payVoucher(clientVoucher.getId()))
                .isInstanceOf(VoucherAccessDeniedException.class)
                .hasMessage("error.business.voucher.notOwner");
    }

    @Test
    @DisplayName("Перевірка права на відгук (hasCompletedPaidVoucher) та отримання списку ваучерів користувача")
    @WithMockUser(username = "client@example.com", authorities = "voucher:read_own")
    void hasCompletedPaidVoucher_and_getUserVouchers() {
        // Завершений оплачений ваучер (дата виїзду в минулому)
        saveVoucher(client, regularTour, VoucherStatus.PAID, new BigDecimal("2000.00"),
                LocalDate.now().minusDays(10), LocalDate.now().minusDays(5));

        boolean canReview = voucherService.hasCompletedPaidVoucher(client.getEmail(), regularTour.getId());
        List<VoucherResponseDto> userVouchers = voucherService.getUserVouchers();

        assertThat(canReview).isTrue();
        assertThat(userVouchers).hasSize(1);
        assertThat(userVouchers.get(0).getTourTitle()).isEqualTo("Відпочинок у Карпатах");
        assertThat(voucherService.countByStatus(VoucherStatus.PAID)).isEqualTo(1L);
    }

    @Test
    @DisplayName("Spring Security: виклик методу без необхідного authority кидає AccessDeniedException")
    @WithMockUser(username = "client@example.com", authorities = "voucher:read_own")
    void createVoucher_withoutCreateAuthority_throwsSecurityAccessDenied() {
        BookVoucherDto request = new BookVoucherDto(
                regularTour.getId(), 1, LocalDate.now().plusDays(2), LocalDate.now().plusDays(4));

        assertThatThrownBy(() -> voucherService.createVoucher(request))
                .isInstanceOf(AccessDeniedException.class);
    }

    private User saveUser(String email, String firstName, String lastName, BigDecimal balance) {
        User user = new User();
        user.setEmail(email);
        user.setPassword("encoded_password");
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setRole(UserRole.USER);
        user.setBalance(balance);
        user.setActive(true);
        return userRepository.save(user);
    }

    private Tour saveTour(String title, BigDecimal pricePerNight, int maxPeople,
                          boolean hot, LocalDate fixedStart, LocalDate fixedEnd, BigDecimal discount) {
        Tour tour = new Tour();
        tour.setTitle(title);
        tour.setDescription("Опис тестового туру");
        tour.setPricePerNight(pricePerNight);
        tour.setDefaultDurationDays(7);
        tour.setMaxAmountOfPeople(maxPeople);
        tour.setAvailable(true);
        tour.setHot(hot);
        tour.setFixedStartDate(fixedStart);
        tour.setFixedEndDate(fixedEnd);
        tour.setHotDiscountPercentage(discount);
        tour.setCountry(CountryType.UKRAINE);
        tour.setHotelRating(HotelRating.FOUR_STARS);
        tour.setTypeOfMealPlan(HotelMealPlan.ALL_INCLUSIVE);
        tour.setTypeOfTransfer(TransferType.TRAIN);
        tour.setTypeOfTour(TourType.LEISURE);
        return tourRepository.save(tour);
    }

    private Voucher saveVoucher(User user, Tour tour, VoucherStatus status, BigDecimal price,
                                LocalDate arrival, LocalDate eviction) {
        Voucher voucher = new Voucher();
        voucher.setUser(user);
        voucher.setTour(tour);
        voucher.setAmountOfPeople(1);
        voucher.setArrivalDate(arrival);
        voucher.setEvictionDate(eviction);
        voucher.setFinalPrice(price);
        voucher.setStatus(status);
        return voucherRepository.save(voucher);
    }
}