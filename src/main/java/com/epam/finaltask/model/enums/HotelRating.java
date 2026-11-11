package com.epam.finaltask.model.enums;

import lombok.Getter;

@Getter
public enum HotelRating {
    ONE_STAR("1 Star"),
    TWO_STARS("2 Stars"),
    THREE_STARS("3 Stars"),
    FOUR_STARS("4 Stars"),
    FIVE_STARS("5 Stars");

    private final String displayName;

    HotelRating(String displayName) {
        this.displayName = displayName;
    }
}
