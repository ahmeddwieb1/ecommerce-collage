package com.example.ecommerce.controller;

import com.example.ecommerce.dto.OrderDTO;
import com.example.ecommerce.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/orders", produces = MediaType.APPLICATION_JSON_VALUE)
public class OrderResource {

    private final OrderService orderService;

    public OrderResource(OrderService orderService) {
        this.orderService = orderService;
    }

    // المستخدم: إنشاء طلب جديد
    @PostMapping("/user/create")
    @Operation(summary = "Create a new order")
    @ApiResponse(responseCode = "201", description = "Order created successfully")
    public ResponseEntity<Long> createOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody @Valid OrderDTO orderDTO) {
        Long userId = Long.parseLong(userDetails.getUsername()); // افتراض أن username هو userId
        Long orderId = orderService.createOrder(userId, orderDTO);
        return new ResponseEntity<>(orderId, HttpStatus.CREATED);
    }

    // المستخدم: الحصول على طلب محدد
    @GetMapping("/user/{id}")
    @Operation(summary = "Get order by ID for current user")
    public ResponseEntity<OrderDTO> getUserOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Long userId = Long.parseLong(userDetails.getUsername());
        OrderDTO order = orderService.getUserOrder(id, userId);
        return ResponseEntity.ok(order);
    }

    // المستخدم: الحصول على جميع طلباته
    @GetMapping("/user")
    @Operation(summary = "Get all orders for current user")
    public ResponseEntity<List<OrderDTO>> getUserOrders(
            @AuthenticationPrincipal UserDetails userDetails) {
        Long userId = Long.parseLong(userDetails.getUsername());
        List<OrderDTO> orders = orderService.getUserOrders(userId);
        return ResponseEntity.ok(orders);
    }

    // المستخدم: إلغاء طلب
    @DeleteMapping("/user/{id}/cancel")
    @Operation(summary = "Cancel an order")
    @ApiResponse(responseCode = "204", description = "Order canceled successfully")
    public ResponseEntity<Void> cancelOrder(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        Long userId = Long.parseLong(userDetails.getUsername());
        orderService.cancelOrder(id, userId);
        return ResponseEntity.noContent().build();
    }

    // الطرق العامة المتبقية (للمشرف)
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrder(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.get(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Long> updateOrder(@PathVariable Long id,
                                            @RequestBody @Valid OrderDTO orderDTO) {
        orderService.update(id, orderDTO);
        return ResponseEntity.ok(id);
    }

    @DeleteMapping("/{id}")
    @ApiResponse(responseCode = "204")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}