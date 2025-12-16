package com.example.ecommerce.controller;

import com.example.ecommerce.dto.OrderProductDTO;
import com.example.ecommerce.service.OrderProductService;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping(value = "/api/orderProducts", produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderProductResource {

    private final OrderProductService orderProductService;

    public OrderProductResource(final OrderProductService orderProductService) {
        this.orderProductService = orderProductService;
    }

    @GetMapping
    public ResponseEntity<List<OrderProductDTO>> getAllOrderProducts() {
        return ResponseEntity.ok(orderProductService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderProductDTO> getOrderProduct(
            @PathVariable(name = "id") final Long id) {
        return ResponseEntity.ok(orderProductService.get(id));
    }

    @PostMapping
    @ApiResponse(responseCode = "201")
    public ResponseEntity<Long> createOrderProduct(
            @RequestBody @Valid final OrderProductDTO orderProductDTO) {
        final Long createdId = orderProductService.create(orderProductDTO);
        return new ResponseEntity<>(createdId, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateOrderProduct(@PathVariable(name = "id") final Long id,
            @RequestBody @Valid final OrderProductDTO orderProductDTO) {
        orderProductService.update(id, orderProductDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteOrderProduct(@PathVariable(name = "id") final Long id) {
        orderProductService.delete(id);
        return ResponseEntity.noContent().build();
    }

}
