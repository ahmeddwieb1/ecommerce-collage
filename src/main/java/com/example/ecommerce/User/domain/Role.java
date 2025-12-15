package com.example.ecommerce.User.domain;

import jakarta.persistence.*;
import lombok.*;


@Data
@Entity
@Setter
@Getter
@NoArgsConstructor
public class Role {
    @Id
    @Column(nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private AppRole rolename;

    public Role(AppRole rolename) {
        this.rolename = rolename;
    }

}
