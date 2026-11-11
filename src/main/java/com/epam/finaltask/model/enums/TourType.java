package com.epam.finaltask.model.enums;

import lombok.Getter;

@Getter
public enum TourType {
    HEALTH("Health"),
    SPORTS("Sports"),
    LEISURE("Leisure"),
    SAFARI("Safari"),
    WINE("Wine"),
    ECO("Eco"),
    ADVENTURE("Adventure"),
    CULTURAL("Cultural");

    private final String displayName;

    TourType(String displayName) {
        this.displayName = displayName;
    }
}

