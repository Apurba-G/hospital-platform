package com.hospital.auth.security;

import com.hospital.auth.constant.SecurityConstants;
import com.hospital.auth.entity.Permission;
import com.hospital.auth.entity.Role;
import com.hospital.auth.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public class CustomUserDetails implements UserDetails {

    private final UUID id;
    private final String username;
    private final String email;
    private final String password;
    private final boolean accountLocked;
    private final boolean enabled;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(User user) {
        this.id = user.getId();
        this.username = user.getUsername();
        this.email = user.getEmail();
        this.password = user.getPasswordHash();
        this.accountLocked = user.isLocked();
        this.enabled = switch (user.getAccountStatus()) {
            case ACTIVE -> true;
            default -> false;
        };

        List<GrantedAuthority> roleAuthorities = user.getRoles() != null ?
                user.getRoles().stream()
                        .map(Role::getName)
                        .map(name -> name.startsWith(SecurityConstants.ROLE_PREFIX) ? name : SecurityConstants.ROLE_PREFIX + name)
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList()) : new ArrayList<>();

        List<GrantedAuthority> permissionAuthorities = user.getRoles() != null ?
                user.getRoles().stream()
                        .filter(role -> role != null && role.getPermissions() != null)
                        .flatMap(role -> role.getPermissions().stream())
                        .map(Permission::getName)
                        .distinct()
                        .map(SimpleGrantedAuthority::new)
                        .collect(Collectors.toList()) : new ArrayList<>();

        this.authorities = Stream.concat(roleAuthorities.stream(), permissionAuthorities.stream())
                .collect(Collectors.toList());
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return !accountLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}