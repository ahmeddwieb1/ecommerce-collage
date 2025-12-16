package com.example.ecommerce.controller;

import com.example.ecommerce.dto.CartProductDTO;
import com.example.ecommerce.service.CartProductService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/api/cartProducts", produces = MediaType.APPLICATION_JSON_VALUE)
public class CartProductResource {

    private final CartProductService cartProductService;

    public CartProductResource(final CartProductService cartProductService) {
        this.cartProductService = cartProductService;
    }

    @GetMapping
    public ResponseEntity<List<CartProductDTO>> getAllCartProducts() {
        return ResponseEntity.ok(cartProductService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CartProductDTO> getCartProduct(@PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(cartProductService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createCartProduct(
            @RequestBody @Valid final CartProductDTO cartProductDTO) {
        final Long createdId = cartProductService.create(cartProductDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateCartProduct(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final CartProductDTO cartProductDTO) {
        cartProductService.update(id, cartProductDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteCartProduct(@PathVariable(name = "id") final Long id) {
        cartProductService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
