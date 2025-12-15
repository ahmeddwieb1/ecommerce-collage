package com.example.ecommerce.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
public class ProductImageDTO {

    private Long id;

    @Size(max = 255)
    private String publicId;

    @Size(max = 255)
    private String url;

    @NotNull
    private Long product;

}
