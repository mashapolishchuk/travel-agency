package com.epam.finaltask.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.epam.finaltask.model.enums.Permission.*;

@Getter
@RequiredArgsConstructor
public enum UserRole {
    USER(Set.of(
            TOUR_READ,
            VOUCHER_READ_OWN,
            VOUCHER_CREATE,
            VOUCHER_PAY,
            USER_CHANGE_BALANCE,
            USER_PROFILE_MANAGE
    )),
    MANAGER(Set.of(
            TOUR_READ,
            VOUCHER_READ_ALL,
            VOUCHER_CHANGE_STATUS,
            TOUR_HOT_STATUS_UPDATE,
            USER_PROFILE_MANAGE
    )),
    ADMIN(Set.of(
            TOUR_READ, TOUR_CREATE, TOUR_UPDATE, TOUR_DELETE,
            TOUR_AVAILABILITY_UPDATE, TOUR_HOT_STATUS_UPDATE,
            VOUCHER_READ_ALL, VOUCHER_CHANGE_STATUS,
            USER_PROFILE_MANAGE, USER_STATUS_MANAGE
    ));

    private final Set<Permission> permissions;

    public List<SimpleGrantedAuthority> getAuthorities(){
        List<SimpleGrantedAuthority> authorities = getPermissions().stream()
                .map(permission -> new SimpleGrantedAuthority(permission.getPermission()))
                .collect(Collectors.toCollection(ArrayList::new));
        authorities.add(new SimpleGrantedAuthority("ROLE_" + this.name()));
        return authorities;
    }
}

