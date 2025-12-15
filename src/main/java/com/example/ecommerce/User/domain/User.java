package com.example.ecommerce.User.domain;

import com.example.ecommerce.domain.Cart;
import com.example.ecommerce.domain.Order;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;


@Entity
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public class User {

    @Id
    @Column(nullable = false, updatable = false)
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private String username;

    @Column
    private Integer age;

    @Column(nullable = false)
    private String email;

    @Column(length = 50)
    private String phone;

    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @Column(columnDefinition = "longtext")
    private String address;

    @Column
    private String password;

    @Column
    private Long subId;

    @Column(nullable = false)
    private String provider;

    @Column
    private String profilePublicId;

    @Column
    private String profileUrl;

    @Column(columnDefinition = "tinyint", length = 1)
    private Boolean isconfirmed;

    @Column(columnDefinition = "tinyint", length = 1)
    private Boolean isbanned;

    @Column
    private OffsetDateTime createdAt;

    @Column
    private OffsetDateTime updatedAt;

    @OneToMany(mappedBy = "user")
    private Set<Cart> userCarts = new HashSet<>();

    @OneToMany(mappedBy = "user")
    private Set<Order> userOrders = new HashSet<>();

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private OffsetDateTime dateCreated;

    @LastModifiedDate
    @Column(nullable = false)
    private OffsetDateTime lastUpdated;


    public User(@NotBlank @Size(min = 3, max = 20) String username,
                @NotBlank @Size(max = 50) @Email String email,
                String validpassword) {
        this.username = username;
        this.email = email;
        this.password = validpassword;
    }


    public User() {

    }
}
