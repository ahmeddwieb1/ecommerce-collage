package com.example.ecommerce.security.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@NoArgsConstructor
@Data
public class UserDetailsImp implements UserDetails {
    private static final long serialVersionUID = 1L;

    private Long id; // تغيير من ObjectId إلى Long لMySQL
    private String username;
    private String email;
    private Boolean isBanned;
    private Boolean isConfirmed;

    @JsonIgnore
    private String password;

    private Collection<? extends GrantedAuthority> authorities;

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

    public static UserDetailsImp build(com.example.ecommerce.domain.User user) {
        // تحويل Role enum إلى GrantedAuthority
        GrantedAuthority authority = new SimpleGrantedAuthority("ROLE_" + user.getRole().name());

        return new UserDetailsImp(
                user.getId(),
                user.getUserName() != null ? user.getUserName() : user.getEmail(),
                user.getEmail(),
                user.getPassword(),
                user.getIsBanned(),
                user.getIsConfirmed(),
                List.of(authority)
        );
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() {
        return isBanned == null || !isBanned;
    }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() {
        return isConfirmed == null || isConfirmed;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImp user = (UserDetailsImp) o;
        return Objects.equals(id, user.id);
    }
}