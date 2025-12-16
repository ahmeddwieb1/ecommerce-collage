package com.example.ecommerce.controller;

import com.example.ecommerce.dto.CartDTO;
import com.example.ecommerce.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/carts", produces = MediaType.APPLICATION_JSON_VALUE)
@Validated
@Tag(name = "Cart", description = "Cart management APIs")
public class CartResource {

    private final CartService cartService;

    public CartResource(final CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    @Operation(summary = "Get all carts")
    public ResponseEntity<List<CartDTO>> getAllCarts() {
        return ResponseEntity.ok(cartService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get cart by ID")
    public ResponseEntity<CartDTO> getCart(@PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(cartService.get(id));
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user's cart")
    public ResponseEntity<CartDTO> getUserCart(@PathVariable(name = "userId") final Long userId) {
        return ResponseEntity.ok(cartService.getUserCart(userId));
    }

    @PostMapping
    @Operation(summary = "Create a new cart")
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createCart(@RequestBody @Valid final CartDTO cartDTO) {
        final Long createdId = cartService.create(cartDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PostMapping("/{userId}/add")
    @Operation(summary = "Add product to cart")
    public ResponseEntity<Void> addToCart(
            @PathVariable(name = "userId") Long userId,
            @RequestParam @NotNull Long productId,
            @RequestParam @Min(1) Integer quantity) {
        cartService.addToCart(userId, productId, quantity);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{userId}/update")
    @Operation(summary = "Update product quantity in cart")
    public ResponseEntity<Void> updateCartItem(
            @PathVariable(name = "userId") Long userId,
            @RequestParam @NotNull Long productId,
            @RequestParam @Min(0) Integer quantity) {
        cartService.updateCartItem(userId, productId, quantity);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{userId}/remove")
    @Operation(summary = "Remove product from cart")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> removeFromCart(
            @PathVariable(name = "userId") Long userId,
            @RequestParam @NotNull Long productId) {
        cartService.removeFromCart(userId, productId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{userId}/clear")
    @Operation(summary = "Clear user's cart")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> clearCart(@PathVariable(name = "userId") Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update cart")
    public ResponseEntity<Long> updateCart(@PathVariable(name = "id") final Long id,
                                           @RequestBody @Valid final CartDTO cartDTO) {
        cartService.update(id, cartDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete cart")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteCart(@PathVariable(name = "id") final Long id) {
        cartService.delete(id);
        return ResponseEntity.noContent().build();
    }
}