package com.ecom.order.controller;

import com.ecom.order.dao.orderDao.OrderResponseDAO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ecom.order.service.orderService.OrderService;

import java.util.Optional;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDAO> createOrder(@RequestHeader("X-User-Id") String userId){
        return orderService.createOrder(userId)
                .map(orderResponseDAO -> new ResponseEntity<>(orderResponseDAO, HttpStatus.CREATED))
                .orElseGet(()-> ResponseEntity.badRequest().build());
    }
    @GetMapping("/{orderId}/{userId}")
    public ResponseEntity<?> getOrderDetails(@PathVariable String userId,
                                             @PathVariable Long orderId) {
        Optional<OrderResponseDAO> order = orderService.getOrderDetails(userId, orderId);
        if (order.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("modal.Order not found.");
        }
        return ResponseEntity.ok(order.get());
    }

    @PatchMapping("/cancel/{orderId}/{userId}")
    public ResponseEntity<?> cancelOrder(@PathVariable String userId,
                                         @PathVariable Long orderId) {
        boolean cancelled = orderService.cancelOrder(userId, orderId);
        if (!cancelled) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Unable to cancel order.");
        }
        return ResponseEntity.ok("modal.Order cancelled successfully.");
    }

    @PatchMapping("/return/{orderId}/{userId}")
    public ResponseEntity<?> returnOrder(@PathVariable String userId,
                                         @PathVariable Long orderId) {
        boolean returned = orderService.returnOrder(userId, orderId);
        if (!returned) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Unable to return order.");
        }
        return ResponseEntity.ok("modal.Order return initiated successfully.");
    }

}
