package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.tour.TourDetailsDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.exception.business.TourNotFoundException;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.service.TourService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.filter.OncePerRequestFilter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
        controllers = TourWebController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class TourWebControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TourService tourService;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    @Test
    @DisplayName("GET /tours/{id}: returns details view with the resolved tour")
    void showTourDetails_returnsDetailsViewWithTour() throws Exception {
        UUID tourId = UUID.randomUUID();
        TourDetailsDto details = TourDetailsDto.builder()
                .id(tourId)
                .title("Carpathian Escape")
                .description("Mountains and fresh air")
                .pricePerNight(new BigDecimal("120.00"))
                .imageUrl("carpathians.jpg")
                .defaultDurationDays(7)
                .isAvailable(true)
                .country(CountryType.UKRAINE)
                .tourType(TourType.LEISURE)
                .hotelMealPlan(HotelMealPlan.HALF_BOARD)
                .hotelRating(HotelRating.FOUR_STARS)
                .transferType(TransferType.BUS)
                .maxAmountOfPeople(12)
                .isHot(false)
                .fixedStartDate(LocalDate.now().plusDays(1))
                .fixedEndDate(LocalDate.now().plusDays(5))
                .averageRating(4.5)
                .reviews(List.of())
                .build();
        when(tourService.getTourDetails(tourId)).thenReturn(details);

        mockMvc.perform(get("/tours/{id}", tourId))
                .andExpect(status().isOk())
                .andExpect(view().name("tours/tour-details"))
                .andExpect(model().attribute("tour", details))
                .andExpect(content().string(containsString("type=\"date\"")));

        verify(tourService).getTourDetails(tourId);
    }

    @Test
    @DisplayName("GET /tours/{id}: hot tour hides date pickers and submits the tour's fixed dates")
    void showTourDetails_whenHotTour_usesFixedDatesInsteadOfDatePickers() throws Exception {
        UUID tourId = UUID.randomUUID();
        LocalDate fixedStart = LocalDate.now().plusDays(10);
        LocalDate fixedEnd = LocalDate.now().plusDays(15);
        TourDetailsDto details = TourDetailsDto.builder()
                .id(tourId)
                .title("Hot Carpathian Escape")
                .description("Limited-time offer")
                .pricePerNight(new BigDecimal("120.00"))
                .imageUrl("carpathians.jpg")
                .defaultDurationDays(5)
                .isAvailable(true)
                .country(CountryType.UKRAINE)
                .tourType(TourType.LEISURE)
                .hotelMealPlan(HotelMealPlan.HALF_BOARD)
                .hotelRating(HotelRating.FOUR_STARS)
                .transferType(TransferType.BUS)
                .maxAmountOfPeople(12)
                .isHot(true)
                .hotDiscountPercentage(new BigDecimal("20"))
                .fixedStartDate(fixedStart)
                .fixedEndDate(fixedEnd)
                .averageRating(4.5)
                .reviews(List.of())
                .build();
        when(tourService.getTourDetails(tourId)).thenReturn(details);

        mockMvc.perform(get("/tours/{id}", tourId))
                .andExpect(status().isOk())
                .andExpect(view().name("tours/tour-details"))
                .andExpect(content().string(not(containsString("type=\"date\""))))
                .andExpect(content().string(containsString("type=\"hidden\" name=\"arrivalDate\"")))
                .andExpect(content().string(containsString("type=\"hidden\" name=\"evictionDate\"")))
                .andExpect(content().string(containsString(fixedStart.toString())))
                .andExpect(content().string(containsString(fixedEnd.toString())));

        verify(tourService).getTourDetails(tourId);
    }

    @Test
    @DisplayName("GET /tours/{id}: returns 404 error view when the tour does not exist")
    void showTourDetails_whenTourNotFound_returnsNotFoundView() throws Exception {
        UUID tourId = UUID.randomUUID();
        when(tourService.getTourDetails(tourId))
                .thenThrow(new TourNotFoundException("error.business.tour.notFound"));

        mockMvc.perform(get("/tours/{id}", tourId))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error/404"));

        verify(tourService).getTourDetails(tourId);
    }

    @Test
    @DisplayName("GET /tours/{id}: returns 400 Bad Request when path variable is not a valid UUID")
    void showTourDetails_whenInvalidUuid_returnsBadRequest() throws Exception {
        mockMvc.perform(get("/tours/{id}", "not-a-valid-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(tourService);
    }
}
