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
            USER_READ, USER_UPDATE, USER_CREATE, USER_DELETE
    )),
    MANAGER(Set.of(
            MANAGER_UPDATE,
            USER_READ
    )),
    ADMIN(Set.of(
            ADMIN_READ, ADMIN_UPDATE, ADMIN_CREATE, ADMIN_DELETE,
            MANAGER_UPDATE,
            USER_READ, USER_UPDATE, USER_CREATE, USER_DELETE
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

