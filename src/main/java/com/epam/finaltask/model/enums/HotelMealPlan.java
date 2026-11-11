package com.epam.finaltask.model.enums;

import lombok.Getter;

@Getter
public enum HotelMealPlan {
    ROOM_ONLY("Room Only"),
    BED_AND_CHAMPAGNE("Bed and Champagne"),
    HALF_BOARD("Half Board"),
    FULL_BOARD("Full Board"),
    ALL_INCLUSIVE("All Inclusive"),
    BREAKFAST_ONLY("Breakfast Only"),
    SELF_CATERING("Self Catering");

    private final String displayName;

    HotelMealPlan(String displayName) {
        this.displayName = displayName;
    }
}
