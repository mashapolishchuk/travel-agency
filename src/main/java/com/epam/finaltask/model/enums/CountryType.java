package com.epam.finaltask.model.enums;

import lombok.Getter;


@Getter
public enum CountryType {
    UKRAINE("Ukraine"),
    TURKEY("Turkey"),
    EGYPT("Egypt"),
    ITALY("Italy"),
    SPAIN("Spain"),
    GERMANY("Germany"),
    GREECE("Greece"),
    POLAND("Poland"),
    AUSTRIA("Austria"),
    FINLAND("Finland");

    private final String displayName;

    CountryType(String displayName) {
        this.displayName = displayName;
    }

}
