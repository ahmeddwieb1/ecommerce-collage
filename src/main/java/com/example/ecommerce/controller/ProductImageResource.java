package com.example.ecommerce.controller;

import com.example.ecommerce.dto.ProductImageDTO;
import com.example.ecommerce.service.ProductImageService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/api/productImages", produces = MediaType.APPLICATION_JSON_VALUE)
public class ProductImageResource {

    private final ProductImageService productImageService;

    public ProductImageResource(final ProductImageService productImageService) {
        this.productImageService = productImageService;
    }

    @GetMapping
    public ResponseEntity<List<ProductImageDTO>> getAllProductImages() {
        return ResponseEntity.ok(productImageService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductImageDTO> getProductImage(
            @PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(productImageService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createProductImage(
            @RequestBody @Valid final ProductImageDTO productImageDTO) {
        final Long createdId = productImageService.create(productImageDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateProductImage(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final ProductImageDTO productImageDTO) {
        productImageService.update(id, productImageDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteProductImage(@PathVariable(name = "id") final Long id) {
        productImageService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
