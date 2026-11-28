package com.epam.finaltask.mapper;

import com.epam.finaltask.config.WktParser;
import com.epam.finaltask.dto.tour.TourDetailsDto;
import com.epam.finaltask.model.Tour;
import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class TourMapperTest {

    @Mock
    private WktParser wktParser;

    private TourMapper tourMapper;

    @BeforeEach
    void setUp() {
        tourMapper = Mappers.getMapper(TourMapper.class);
        ReflectionTestUtils.setField(tourMapper, "wktParser", wktParser);
    }

    @Test
    @DisplayName("toDetailsDto: maps hot tour flag, availability and fixed dates")
    void toDetailsDto_whenHotTour_mapsHotFlagAndFixedDates() {
        LocalDate fixedStart = LocalDate.now().plusDays(10);
        LocalDate fixedEnd = LocalDate.now().plusDays(15);
        Tour tour = Tour.builder()
                .id(UUID.randomUUID())
                .title("Hot Carpathian Escape")
                .description("Limited-time offer")
                .pricePerNight(new BigDecimal("120.00"))
                .photoName("carpathians.jpg")
                .country(CountryType.UKRAINE)
                .typeOfTour(TourType.LEISURE)
                .typeOfMealPlan(HotelMealPlan.HALF_BOARD)
                .typeOfTransfer(TransferType.BUS)
                .hotelRating(HotelRating.FOUR_STARS)
                .maxAmountOfPeople(12)
                .isHot(true)
                .isAvailable(false)
                .hotDiscountPercentage(new BigDecimal("20"))
                .fixedStartDate(fixedStart)
                .fixedEndDate(fixedEnd)
                .build();

        TourDetailsDto dto = tourMapper.toDetailsDto(tour);

        assertThat(dto.getIsHot()).isTrue();
        assertThat(dto.isAvailable()).isFalse();
        assertThat(dto.getHotDiscountPercentage()).isEqualByComparingTo("20");
        assertThat(dto.getFixedStartDate()).isEqualTo(fixedStart);
        assertThat(dto.getFixedEndDate()).isEqualTo(fixedEnd);
        assertThat(dto.getImageUrl()).isEqualTo("carpathians.jpg");
        assertThat(dto.getTourType()).isEqualTo(TourType.LEISURE);
        assertThat(dto.getHotelMealPlan()).isEqualTo(HotelMealPlan.HALF_BOARD);
        assertThat(dto.getTransferType()).isEqualTo(TransferType.BUS);
    }

    @Test
    @DisplayName("toDetailsDto: maps a regular tour as not hot and available")
    void toDetailsDto_whenRegularTour_mapsNotHotAndAvailable() {
        Tour tour = Tour.builder()
                .id(UUID.randomUUID())
                .title("Regular Tour")
                .pricePerNight(new BigDecimal("100.00"))
                .maxAmountOfPeople(10)
                .isHot(false)
                .isAvailable(true)
                .build();

        TourDetailsDto dto = tourMapper.toDetailsDto(tour);

        assertThat(dto.getIsHot()).isFalse();
        assertThat(dto.isAvailable()).isTrue();
        assertThat(dto.getFixedStartDate()).isNull();
        assertThat(dto.getFixedEndDate()).isNull();
    }
}
