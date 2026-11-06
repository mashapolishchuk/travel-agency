package com.epam.finaltask.model;

import java.time.LocalDate;
import java.util.UUID;

import com.epam.finaltask.dto.VoucherDTO;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.UuidGenerator;

@NoArgsConstructor
@Setter
@Getter
@AllArgsConstructor
@Entity
@Table(name = "vouchers")
public class Voucher {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column
    private String title;

    @Column
    private String description;

    @Column
    private Double price;

    @Enumerated(EnumType.STRING)
    @Column
    private TourType tourType;

    @Enumerated(EnumType.STRING)
    @Column
    private TransferType transferType;

    @Enumerated(EnumType.STRING)
    @Column
    private HotelType hotelType;

    @Enumerated(EnumType.STRING)
    @Column
    private VoucherStatus status;

    @Column
    private LocalDate arrivalDate;

    @Column
    private LocalDate evictionDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "userId")
    private User user;

    @Column
    private boolean isHot;


    public void setIsHot(Boolean isHot) {
        this.isHot = isHot;
    }

    public void setUserId(UUID userId) {
        if (userId != null) {
            if (this.user == null) {
                this.user = new User();
            }
            this.user.setId(userId);
        }
    }

    public UUID getUserId() {
        return this.user != null ? this.user.getId() : null;
    }

    public Boolean getIsHot() {
        return isHot;
    }

    public void updateFromDto(VoucherDTO dto) {
        if (dto.getTitle() != null) this.title = dto.getTitle();
        if (dto.getDescription() != null) this.description = dto.getDescription();
        if (dto.getPrice() != null) this.price = dto.getPrice();
        if (dto.getTourType() != null) this.tourType = TourType.valueOf(dto.getTourType());
        if (dto.getTransferType() != null) this.transferType = TransferType.valueOf(dto.getTransferType());
        if (dto.getHotelType() != null) this.hotelType = HotelType.valueOf(dto.getHotelType());
        if (dto.getStatus() != null) this.status = VoucherStatus.valueOf(dto.getStatus());
        if (dto.getArrivalDate() != null) this.arrivalDate = dto.getArrivalDate();
        if (dto.getEvictionDate() != null) this.evictionDate = dto.getEvictionDate();
    }
}
