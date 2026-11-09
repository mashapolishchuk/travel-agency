package com.epam.finaltask.model;

import com.epam.finaltask.model.enums.CountryType;
import com.epam.finaltask.model.enums.HotelMealPlan;
import com.epam.finaltask.model.enums.HotelRating;
import com.epam.finaltask.model.enums.TourType;
import com.epam.finaltask.model.enums.TransferType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.locationtech.jts.geom.Geometry;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tours")
@Getter
@Setter
@NoArgsConstructor
public class Tour extends AuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "is_available", nullable = false)
    private boolean isAvailable = true;

    @Column(nullable = false)
    private String title;

    @Column(name = "price_per_night", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerNight;

    @Column(name = "default_duration_days", nullable = false)
    private Integer defaultDurationDays;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private CountryType country;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type_of_transfer", nullable = false)
    private TransferType typeOfTransfer;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type_of_tour", nullable = false)
    private TourType typeOfTour;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "type_of_meal_plan", nullable = false)
    private HotelMealPlan typeOfMealPlan;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "hotel_rating", nullable = false)
    private HotelRating hotelRating;

    @Column(name = "photo_name")
    private String photoName;

    @Column(name = "route_path", columnDefinition = "geometry(Geometry,4326)")
    private Geometry routePath;

    @Column(name = "max_amount_of_people", nullable = false)
    private Integer maxAmountOfPeople;

    @Column(name = "is_hot", nullable = false)
    private boolean isHot = false;

    @Column(name = "hot_discount_percentage", precision = 5, scale = 2)
    private BigDecimal hotDiscountPercentage;

    @Column(name = "fixed_start_date")
    private LocalDate fixedStartDate;

    @Column(name = "fixed_end_date")
    private LocalDate fixedEndDate;
}
