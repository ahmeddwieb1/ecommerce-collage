package com.example.ecommerce.security.service;

import com.example.ecommerce.User.domain.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class UserDetailsImp implements UserDetails {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String email;

    @JsonIgnore
    private String password;

    private Boolean isBanned;
    private Boolean isConfirmed;
    private Collection<? extends GrantedAuthority> authorities;

    // Modified constructor to include isBanned and isConfirmed
    public UserDetailsImp(Long id, String username, String email, String password,
                          Boolean isBanned, Boolean isConfirmed,
                          Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.isBanned = isBanned;
        this.isConfirmed = isConfirmed;
        this.authorities = authorities;
    }

    public static UserDetailsImp build(User user) {
        // Assuming role is stored as a single string in User entity
        List<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(user.getRole() != null ? String.valueOf(user.getRole()) : "ROLE_USER")
        );

        return new UserDetailsImp(
                user.getId(),
                user.getUsername() != null ? user.getUsername() : user.getEmail(),
                user.getEmail(),
                user.getPassword(),
                user.getIsbanned() != null ? user.getIsbanned() : false,
                user.getIsconfirmed() != null ? user.getIsconfirmed() : false,
                authorities
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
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
        // Now we have access to isBanned
        return isBanned == null || !isBanned;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        // Now we have access to isConfirmed
        return isConfirmed == null || isConfirmed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserDetailsImp user = (UserDetailsImp) o;
        return Objects.equals(id, user.id);
    }
}