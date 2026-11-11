package com.epam.finaltask.model.enums;

import lombok.Getter;

@Getter
public enum TransferType {
    BUS("Bus"),
    TRAIN("Train"),
    PLANE("Plane"),
    SHIP("Ship"),
    PRIVATE_CAR("Private Car");

    private final String displayName;

    TransferType(String displayName) {
        this.displayName = displayName;
    }
}
