package com.example.ecommerce.User.DTO;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;


@Getter
@Setter
public class UserDTO {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String name;

    @Size(max = 255)
    private String userName;

    private Integer age;

    @NotNull
    @Size(max = 255)
    private String email;

    @Size(max = 50)
    private String phone;

    @Size(max = 255)
    private String role;

    private String address;

    @Size(max = 255)
    private String password;

    private Long subId;

    @NotNull
    @Size(max = 255)
    private String provider;

    @Size(max = 255)
    private String profilePublicId;

    @Size(max = 255)
    private String profileUrl;

    private Boolean isconfirmed;

    private Boolean isbanned;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
