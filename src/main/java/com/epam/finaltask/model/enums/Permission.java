package com.epam.finaltask.model.enums;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Permission {
    TOUR_READ("tour:read"),
    TOUR_CREATE("tour:create"),
    TOUR_UPDATE("tour:update"),
    TOUR_DELETE("tour:delete"),
    TOUR_AVAILABILITY_UPDATE("tour:availability_update"),
    TOUR_HOT_STATUS_UPDATE("tour:hot_status_update"),

    VOUCHER_CREATE("voucher:create"),
    VOUCHER_READ_OWN("voucher:read_own"),
    VOUCHER_READ_ALL("voucher:read_all"),
    VOUCHER_CHANGE_STATUS("voucher:change_voucher_status"),
    VOUCHER_PAY("voucher:pay_for_voucher"),

    USER_PROFILE_MANAGE("user:profile_manage"),
    USER_CHANGE_BALANCE("user:change_balance"),
    USER_STATUS_MANAGE("user:status_manage");

    private final String permission;
}
