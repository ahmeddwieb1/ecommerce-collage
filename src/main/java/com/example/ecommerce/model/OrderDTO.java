package com.example.ecommerce.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;


@Getter
@Setter
public class OrderDTO {

    private Long id;

    @NotNull
    @Size(max = 50)
    private String phone;

    @NotNull
    private String address;

    @Size(max = 255)
    private String paymentId;

    @Size(max = 50)
    private String paymentMethod;

    @Digits(integer = 10, fraction = 2)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @Schema(type = "string", example = "51.08")
    private BigDecimal totalPrice;

    @Size(max = 255)
    private String status;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

    @NotNull
    private Long user;

}
