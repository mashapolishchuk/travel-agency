package com.epam.finaltask.dto;

import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;


@RequiredArgsConstructor
public class VoucherDTO {

	@NotNull
    private UUID id;

	@NotNull
    private String title;

	@NotNull
    private String description;

	@NotNull
    private Double price;

	@NotNull
    private String tourType;

	@NotNull
    private String transferType;

	@NotNull
    private String hotelType;

	@NotNull
    private String status;

	@NotNull
    private LocalDate arrivalDate;

	@NotNull
    private LocalDate evictionDate;

	@NotNull
    private UUID userId;

	@NotNull
    private Boolean isHot;

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public String getTourType() {
		return tourType;
	}

	public void setTourType(String tourType) {
		this.tourType = tourType;
	}

	public String getTransferType() {
		return transferType;
	}

	public void setTransferType(String transferType) {
		this.transferType = transferType;
	}

	public String getHotelType() {
		return hotelType;
	}

	public void setHotelType(String hotelType) {
		this.hotelType = hotelType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public LocalDate getArrivalDate() {
		return arrivalDate;
	}

	public void setArrivalDate(LocalDate arrivalDate) {
		this.arrivalDate = arrivalDate;
	}

	public LocalDate getEvictionDate() {
		return evictionDate;
	}

	public void setEvictionDate(LocalDate evictionDate) {
		this.evictionDate = evictionDate;
	}

	public UUID getUserId() {
		return userId;
	}

	public void setUserId(UUID userId) {
		this.userId = userId;
	}

	public Boolean getIsHot() {
		return isHot;
	}

	public void setIsHot(Boolean isHot) {
		this.isHot = isHot;
	}
    
}
