package com.example.ecomm2.controller;

import com.example.ecomm2.dto.OrderDTO;
import com.example.ecomm2.model.OrderRequest;
import com.example.ecomm2.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;

    @Autowired
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/place/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<OrderDTO> placeOrder(
            @PathVariable Long userId,
            @RequestBody OrderRequest orderRequest) {
        OrderDTO orderDTO = orderService.placeOrder(
                userId,
                orderRequest.getProductQuantities(),
                orderRequest.getTotalAmount()
        );
        return ResponseEntity.ok(orderDTO);
    }

    @GetMapping("/all-orders")
    @PreAuthorize("hasRole('ADMIN')") // Only admin can see all orders
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        List<OrderDTO> orders = orderService.getAllOrders();
        return ResponseEntity.ok(orders);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<OrderDTO>> getOrderByUser(@PathVariable Long userId) {
        List<OrderDTO> userOrders = orderService.getOrderByUser(userId);
        return ResponseEntity.ok(userOrders);
    }
}