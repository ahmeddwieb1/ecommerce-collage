package com.example.ecommerce.model;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;


@Getter
@Setter
public class CategoryDTO {

    private Long id;

    @NotNull
    @Size(max = 255)
    private String name;

    @NotNull
    @Size(max = 255)
    private String description;

    @Size(max = 255)
    private String imagePublicId;

    @Size(max = 255)
    private String imageUrl;

    private Integer productNum;

    private OffsetDateTime createdAt;

    private OffsetDateTime updatedAt;

}
