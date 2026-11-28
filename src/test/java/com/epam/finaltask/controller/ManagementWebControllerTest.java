package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.tour.TourCreateDto;
import com.epam.finaltask.dto.tour.TourManagementDto;
import com.epam.finaltask.dto.tour.TourManagementRequestDto;
import com.epam.finaltask.dto.tour.TourUpdateHotDto;
import com.epam.finaltask.dto.user.UserResponseDto;
import com.epam.finaltask.dto.voucher.AdminVoucherDto;
import com.epam.finaltask.dto.voucher.VoucherFilterDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.model.enums.UserRole;
import com.epam.finaltask.model.enums.VoucherStatus;
import com.epam.finaltask.service.TourService;
import com.epam.finaltask.service.UserService;
import com.epam.finaltask.service.VoucherService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.BindingResult;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
        controllers = ManagementWebController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class ManagementWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VoucherService voucherService;

    @MockitoBean
    private TourService tourService;

    @MockitoBean
    private UserService userService;

    @MockitoBean
    private FormErrorFlash formErrorFlash;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    @MockitoBean
    private WktParser wktParser;

    private UUID tourId;
    private UUID voucherId;
    private UUID userId;

    @BeforeEach
    void setUp() {
        tourId = UUID.randomUUID();
        voucherId = UUID.randomUUID();
        userId = UUID.randomUUID();
    }

    // ==================== GET /management/vouchers ====================

    @Test
    @DisplayName("GET /management/vouchers: returns view with vouchers page, pending and paid counts")
    void showVouchersManagementPage_returnsViewWithPageAndCounts() throws Exception {
        AdminVoucherDto voucher = AdminVoucherDto.builder()
                .id(voucherId)
                .createdAt(LocalDateTime.now())
                .userFullName("Maria Polishchuk")
                .userEmail("maria@example.com")
                .tourId(tourId)
                .tourTitle("Carpathian Escape")
                .arrivalDate(LocalDate.now().plusDays(1))
                .evictionDate(LocalDate.now().plusDays(5))
                .amountOfPeople(2)
                .finalPrice(new BigDecimal("240.00"))
                .status(VoucherStatus.PENDING)
                .build();
        Page<AdminVoucherDto> vouchersPage = new PageImpl<>(List.of(voucher));
        when(voucherService.getAllVouchers(any(VoucherFilterDto.class), any(Pageable.class)))
                .thenReturn(vouchersPage);
        when(voucherService.countByStatus(VoucherStatus.PENDING)).thenReturn(3L);
        when(voucherService.countByStatus(VoucherStatus.PAID)).thenReturn(7L);

        mockMvc.perform(get("/management/vouchers"))
                .andExpect(status().isOk())
                .andExpect(view().name("management/vouchers"))
                .andExpect(model().attribute("vouchersPage", vouchersPage))
                .andExpect(model().attribute("pendingCount", 3L))
                .andExpect(model().attribute("paidCount", 7L));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(voucherService).getAllVouchers(any(VoucherFilterDto.class), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(6);
        assertThat(pageableCaptor.getValue().getSort())
                .isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
        verify(voucherService).countByStatus(VoucherStatus.PENDING);
        verify(voucherService).countByStatus(VoucherStatus.PAID);
    }

    @Test
    @DisplayName("GET /management/vouchers: redirects with flash error when status filter cannot be bound")
    void showVouchersManagementPage_whenInvalidStatusFilter_redirectsWithFlashError() throws Exception {
        when(messages.get(any(MessageSourceResolvable.class))).thenReturn("Invalid status filter");

        mockMvc.perform(get("/management/vouchers").param("status", "NOT_A_STATUS"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/vouchers"))
                .andExpect(flash().attribute("errorMessage", "Invalid status filter"));

        verifyNoInteractions(voucherService);
    }

    // ==================== PATCH /management/vouchers/{id}/status ====================

    @Test
    @DisplayName("PATCH /management/vouchers/{id}/status: changes status and redirects with localized flash")
    void changeStatusOfVoucher_updatesStatusAndRedirectsWithFlash() throws Exception {
        when(messages.get("enum.voucherStatus.PAID")).thenReturn("Paid");
        when(messages.get(eq("flash.voucher.statusChanged"), anyString()))
                .thenReturn("Voucher status successfully changed to Paid");

        mockMvc.perform(patch("/management/vouchers/{id}/status", voucherId)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("status", "PAID"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/vouchers"))
                .andExpect(flash().attribute("successMessage",
                        "Voucher status successfully changed to Paid"));

        verify(voucherService).changeVoucherStatus(voucherId, VoucherStatus.PAID);
        verify(messages).get("enum.voucherStatus.PAID");
        verify(messages).get(eq("flash.voucher.statusChanged"), anyString());
    }

    // ==================== GET /management/users ====================

    @Test
    @DisplayName("GET /management/users: binds search and role, returns users page")
    void showUsersManagementPage_returnsViewWithFilteredUsers() throws Exception {
        Page<UserResponseDto> usersPage = new PageImpl<>(List.of(UserResponseDto.builder()
                .id(userId)
                .firstName("Maria")
                .lastName("Polishchuk")
                .email("maria@example.com")
                .phoneNumber("+380501234567")
                .role(UserRole.USER)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build()));
        when(userService.findUsersBySearchAndRole(eq("maria"), eq(UserRole.USER), any(Pageable.class)))
                .thenReturn(usersPage);

        mockMvc.perform(get("/management/users")
                        .param("search", "maria")
                        .param("role", "USER"))
                .andExpect(status().isOk())
                .andExpect(view().name("management/users"))
                .andExpect(model().attribute("usersPage", usersPage));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(userService).findUsersBySearchAndRole(eq("maria"), eq(UserRole.USER), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(6);
        assertThat(pageableCaptor.getValue().getSort())
                .isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Test
    @DisplayName("GET /management/users: passes null search and role when filters are absent")
    void showUsersManagementPage_withoutFilters_passesNulls() throws Exception {
        when(userService.findUsersBySearchAndRole(isNull(), isNull(), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/management/users"))
                .andExpect(status().isOk())
                .andExpect(view().name("management/users"));

        verify(userService).findUsersBySearchAndRole(isNull(), isNull(), any(Pageable.class));
    }

    // ==================== POST /management/users/{id}/status ====================

    @Test
    @DisplayName("POST /management/users/{id}/status: changes user status and redirects with flash")
    void changeUserStatus_updatesAndRedirectsWithFlash() throws Exception {
        when(messages.get("flash.user.statusUpdated")).thenReturn("User status updated");

        mockMvc.perform(post("/management/users/{id}/status", userId)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("active", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/users"))
                .andExpect(flash().attribute("successMessage", "User status updated"));

        verify(userService).changeUserStatus(userId, false);
        verify(messages).get("flash.user.statusUpdated");
    }

    // ==================== GET /management/tours ====================

    @Test
    @DisplayName("GET /management/tours: returns view with page, search term and descending sort direction")
    void showToursManagementPage_returnsViewWithPageSearchAndSortDir() throws Exception {
        TourManagementDto tour = TourManagementDto.builder()
                .id(tourId)
                .title("Carpathian Escape")
                .description("Mountains and fresh air")
                .pricePerNight(new BigDecimal("120.00"))
                .defaultDurationDays(7)
                .maxAmountOfPeople(12)
                .isAvailable(true)
                .country(CountryType.UKRAINE)
                .typeOfTour(TourType.LEISURE)
                .typeOfTransfer(TransferType.BUS)
                .typeOfMealPlan(HotelMealPlan.HALF_BOARD)
                .hotelRating(HotelRating.FOUR_STARS)
                .photoName("carpathians.jpg")
                .hot(false)
                .fixedStartDate(LocalDate.now().plusDays(1))
                .fixedEndDate(LocalDate.now().plusDays(5))
                .hasVouchers(false)
                .createdAt(LocalDateTime.now())
                .build();
        Page<TourManagementDto> toursPage = new PageImpl<>(List.of(tour));
        when(tourService.getToursForManagement(eq("carpathian"), any(Pageable.class)))
                .thenReturn(toursPage);

        mockMvc.perform(get("/management/tours").param("search", "carpathian"))
                .andExpect(status().isOk())
                .andExpect(view().name("management/tours"))
                .andExpect(model().attribute("toursPage", toursPage))
                .andExpect(model().attribute("search", "carpathian"))
                .andExpect(model().attribute("sortDir", "desc"));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(tourService).getToursForManagement(eq("carpathian"), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(5);
        assertThat(pageableCaptor.getValue().getSort())
                .isEqualTo(Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Test
    @DisplayName("GET /management/tours: exposes ascending sort direction when requested")
    void showToursManagementPage_whenAscendingSort_setsSortDirAsc() throws Exception {
        when(tourService.getToursForManagement(any(), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/management/tours").param("sort", "createdAt,asc"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sortDir", "asc"));
    }

    @Test
    @DisplayName("GET /management/tours: normalizes missing search to empty string")
    void showToursManagementPage_withoutSearch_usesEmptyString() throws Exception {
        when(tourService.getToursForManagement(isNull(), any(Pageable.class)))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/management/tours"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("search", ""));

        verify(tourService).getToursForManagement(isNull(), any(Pageable.class));
    }

    // ==================== PATCH /management/tours/{id} ====================

    @Test
    @DisplayName("PATCH /management/tours/{id}: binds form data, updates tour and redirects with flash")
    void changeInfoAboutTour_whenValid_updatesAndRedirectsWithFlash() throws Exception {
        when(messages.get("flash.tour.updated")).thenReturn("Tour updated successfully");

        mockMvc.perform(patch("/management/tours/{id}", tourId)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", tourId.toString())
                        .param("title", "Carpathian Escape")
                        .param("description", "Mountains and fresh air")
                        .param("pricePerNight", "120.00")
                        .param("defaultDurationDays", "7")
                        .param("maxAmountOfPeople", "12")
                        .param("country", CountryType.UKRAINE.name())
                        .param("typeOfTour", TourType.LEISURE.name())
                        .param("typeOfTransfer", TransferType.BUS.name())
                        .param("typeOfMealPlan", HotelMealPlan.HALF_BOARD.name())
                        .param("hotelRating", HotelRating.FOUR_STARS.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/tours"))
                .andExpect(flash().attribute("successMessage", "Tour updated successfully"));

        ArgumentCaptor<TourManagementRequestDto> dtoCaptor =
                ArgumentCaptor.forClass(TourManagementRequestDto.class);
        verify(tourService).updateTourInfo(dtoCaptor.capture());
        TourManagementRequestDto boundDto = dtoCaptor.getValue();
        assertThat(boundDto.getId()).isEqualTo(tourId);
        assertThat(boundDto.getTitle()).isEqualTo("Carpathian Escape");
        assertThat(boundDto.getPricePerNight()).isEqualByComparingTo("120.00");
        assertThat(boundDto.getCountry()).isEqualTo(CountryType.UKRAINE);
        verifyNoInteractions(formErrorFlash);
    }

    @Test
    @DisplayName("PATCH /management/tours/{id}: delegates field errors to FormErrorFlash and redirects")
    void changeInfoAboutTour_whenValidationFails_delegatesToFormErrorFlash() throws Exception {
        mockMvc.perform(patch("/management/tours/{id}", tourId)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("id", tourId.toString())
                        .param("title", "")
                        .param("description", "Mountains and fresh air")
                        .param("pricePerNight", "120.00")
                        .param("defaultDurationDays", "7")
                        .param("maxAmountOfPeople", "12")
                        .param("country", CountryType.UKRAINE.name())
                        .param("typeOfTour", TourType.LEISURE.name())
                        .param("typeOfTransfer", TransferType.BUS.name())
                        .param("typeOfMealPlan", HotelMealPlan.HALF_BOARD.name())
                        .param("hotelRating", HotelRating.FOUR_STARS.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/tours"));

        ArgumentCaptor<BindingResult> bindingCaptor = ArgumentCaptor.forClass(BindingResult.class);
        verify(formErrorFlash).add(
                any(RedirectAttributes.class),
                bindingCaptor.capture(),
                anyMap(),
                eq("editTourForm-" + tourId)
        );
        assertThat(bindingCaptor.getValue().hasFieldErrors("title")).isTrue();
        verifyNoInteractions(tourService);
    }

    // ==================== PATCH /management/tours/{id}/hot ====================

    @Test
    @DisplayName("PATCH /management/tours/{id}/hot: updates hot status when form is valid")
    void changeTourHotStatus_whenValid_updatesHotStatus() throws Exception {
        mockMvc.perform(patch("/management/tours/{id}/hot", tourId)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("hot", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/tours"));

        ArgumentCaptor<TourUpdateHotDto> dtoCaptor = ArgumentCaptor.forClass(TourUpdateHotDto.class);
        verify(tourService).updateHotStatus(eq(tourId), dtoCaptor.capture());
        assertThat(dtoCaptor.getValue().isHot()).isFalse();
        verifyNoInteractions(formErrorFlash);
    }

    @Test
    @DisplayName("PATCH /management/tours/{id}/hot: delegates hot-data validation errors to FormErrorFlash")
    void changeTourHotStatus_whenValidationFails_delegatesToFormErrorFlash() throws Exception {
        mockMvc.perform(patch("/management/tours/{id}/hot", tourId)
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("hot", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/tours"));

        ArgumentCaptor<BindingResult> bindingCaptor = ArgumentCaptor.forClass(BindingResult.class);
        verify(formErrorFlash).add(
                any(RedirectAttributes.class),
                bindingCaptor.capture(),
                anyMap(),
                eq("hotTourForm-" + tourId)
        );
        assertThat(bindingCaptor.getValue().hasFieldErrors("hotDataValid")).isTrue();
        verify(tourService, never()).updateHotStatus(any(), any());
    }

    // ==================== PATCH /management/tours/{id}/availability ====================

    @Test
    @DisplayName("PATCH /management/tours/{id}/availability: updates availability and redirects")
    void changeAvailabilityStatus_updatesAvailability() throws Exception {
        mockMvc.perform(patch("/management/tours/{id}/availability", tourId)
                        .param("available", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/tours"));

        verify(tourService).updateAvailabilityStatus(tourId, false);
    }

    // ==================== GET /management/tours/new ====================

    @Test
    @DisplayName("GET /management/tours/new: returns add-tour view with empty create DTO")
    void showAddTourPage_returnsViewWithEmptyDto() throws Exception {
        mockMvc.perform(get("/management/tours/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("management/add-tour"))
                .andExpect(model().attributeExists("tourCreateDto"))
                .andExpect(model().attribute("tourCreateDto", new TourCreateDto()));
    }

    // ==================== POST /management/tours/new ====================

    @Test
    @DisplayName("POST /management/tours/new: binds form data, creates tour and redirects with flash")
    void addTour_whenValid_createsTourAndRedirectsWithFlash() throws Exception {
        when(messages.get("flash.tour.created")).thenReturn("You have successfully added a new tour");

        mockMvc.perform(post("/management/tours/new")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("title", "Carpathian Escape")
                        .param("description", "Mountains and fresh air")
                        .param("pricePerNight", "120.00")
                        .param("defaultDurationDays", "7")
                        .param("maxAmountOfPeople", "12")
                        .param("country", CountryType.UKRAINE.name())
                        .param("typeOfTour", TourType.LEISURE.name())
                        .param("typeOfTransfer", TransferType.BUS.name())
                        .param("typeOfMealPlan", HotelMealPlan.HALF_BOARD.name())
                        .param("hotelRating", HotelRating.FOUR_STARS.name()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/management/tours"))
                .andExpect(flash().attribute("successMessage",
                        "You have successfully added a new tour"));

        ArgumentCaptor<TourCreateDto> dtoCaptor = ArgumentCaptor.forClass(TourCreateDto.class);
        verify(tourService).createTour(dtoCaptor.capture());
        TourCreateDto boundDto = dtoCaptor.getValue();
        assertThat(boundDto.getTitle()).isEqualTo("Carpathian Escape");
        assertThat(boundDto.getPricePerNight()).isEqualByComparingTo("120.00");
        assertThat(boundDto.getCountry()).isEqualTo(CountryType.UKRAINE);
        assertThat(boundDto.getHotelRating()).isEqualTo(HotelRating.FOUR_STARS);
        verify(messages).get("flash.tour.created");
    }

    @Test
    @DisplayName("POST /management/tours/new: returns add-tour view with field errors when validation fails")
    void addTour_whenValidationFails_returnsAddTourViewWithErrors() throws Exception {
        mockMvc.perform(post("/management/tours/new")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("title", "")
                        .param("description", "Mountains and fresh air")
                        .param("pricePerNight", "0")
                        .param("defaultDurationDays", "0")
                        .param("maxAmountOfPeople", "0")
                        .param("country", CountryType.UKRAINE.name())
                        .param("typeOfTour", TourType.LEISURE.name())
                        .param("typeOfTransfer", TransferType.BUS.name())
                        .param("typeOfMealPlan", HotelMealPlan.HALF_BOARD.name())
                        .param("hotelRating", HotelRating.FOUR_STARS.name()))
                .andExpect(status().isOk())
                .andExpect(view().name("management/add-tour"))
                .andExpect(model().attributeHasFieldErrors(
                        "tourCreateDto", "title", "pricePerNight", "defaultDurationDays", "maxAmountOfPeople"
                ));

        verifyNoInteractions(tourService);
    }
}
