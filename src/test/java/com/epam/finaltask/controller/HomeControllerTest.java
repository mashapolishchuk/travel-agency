package com.epam.finaltask.controller;

import com.epam.finaltask.config.LanguageSwitcher;
import com.epam.finaltask.config.MessageResolver;
import com.epam.finaltask.dto.tour.TourFilterDto;
import com.epam.finaltask.dto.tour.TourResponseDto;
import com.epam.finaltask.exception.ErrorMessages;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import com.epam.finaltask.service.TourService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.security.oauth2.client.autoconfigure.servlet.OAuth2ClientWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.filter.OncePerRequestFilter;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(
        controllers = HomeController.class,
        excludeAutoConfiguration = OAuth2ClientWebSecurityAutoConfiguration.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = OncePerRequestFilter.class
        )
)
@Import(LanguageSwitcher.class)
@AutoConfigureMockMvc(addFilters = false)
class HomeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TourService tourService;

    @MockitoBean
    private MessageResolver messages;

    @MockitoBean
    private ErrorMessages errorMessages;

    @Test
    @DisplayName("GET /: returns catalog view with empty page and all filter enums")
    void showCatalogPage_returnsCatalogViewWithEmptyPageAndFilterEnums() throws Exception {
        Page<TourResponseDto> toursPage = Page.empty();
        when(tourService.getToursCatalog(any(TourFilterDto.class), any(Pageable.class)))
                .thenReturn(toursPage);

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("tours/tour-list"))
                .andExpect(model().attribute("toursPage", toursPage))
                .andExpect(model().attributeExists(
                        "countries", "tourTypes", "hotelMealPlans", "hotelRatings", "transferTypes"));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(tourService).getToursCatalog(any(TourFilterDto.class), pageableCaptor.capture());
        assertThat(pageableCaptor.getValue().getPageNumber()).isZero();
        assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(6);
        assertThat(pageableCaptor.getValue().getSort())
                .isEqualTo(Sort.by(Sort.Direction.ASC, "pricePerNight"));
    }

    @Test
    @DisplayName("GET /: binds filter parameters and renders the returned tours")
    void showCatalogPage_whenFiltersProvided_bindsFiltersAndRendersTours() throws Exception {
        TourResponseDto tour = TourResponseDto.builder()
                .id(UUID.randomUUID())
                .title("Carpathian Escape")
                .description("Mountains and fresh air")
                .pricePerNight(new BigDecimal("120.00"))
                .isHot(false)
                .imageUrl("carpathians.jpg")
                .country(CountryType.UKRAINE)
                .tourType(TourType.LEISURE)
                .hotelMealPlan(HotelMealPlan.HALF_BOARD)
                .hotelRating(HotelRating.FOUR_STARS)
                .transferType(TransferType.BUS)
                .build();
        when(tourService.getToursCatalog(any(TourFilterDto.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(tour)));

        mockMvc.perform(get("/")
                        .param("country", CountryType.UKRAINE.name())
                        .param("tourType", TourType.LEISURE.name())
                        .param("hotelMealPlan", HotelMealPlan.HALF_BOARD.name())
                        .param("hotelRating", HotelRating.FOUR_STARS.name())
                        .param("transferType", TransferType.BUS.name())
                        .param("maxPrice", "500.00"))
                .andExpect(status().isOk())
                .andExpect(view().name("tours/tour-list"));

        ArgumentCaptor<TourFilterDto> filterCaptor = ArgumentCaptor.forClass(TourFilterDto.class);
        verify(tourService).getToursCatalog(filterCaptor.capture(), any(Pageable.class));
        TourFilterDto filter = filterCaptor.getValue();
        assertThat(filter.getCountry()).isEqualTo(CountryType.UKRAINE);
        assertThat(filter.getTourType()).isEqualTo(TourType.LEISURE);
        assertThat(filter.getHotelMealPlan()).isEqualTo(HotelMealPlan.HALF_BOARD);
        assertThat(filter.getHotelRating()).isEqualTo(HotelRating.FOUR_STARS);
        assertThat(filter.getTransferType()).isEqualTo(TransferType.BUS);
        assertThat(filter.getMaxPrice()).isEqualByComparingTo("500.00");
    }

    @Test
    @DisplayName("GET /about-us: returns the about-us view without touching the service")
    void showAboutUsPage_returnsAboutUsView() throws Exception {
        mockMvc.perform(get("/about-us"))
                .andExpect(status().isOk())
                .andExpect(view().name("tours/about-us"));

        verifyNoInteractions(tourService);
    }
}
