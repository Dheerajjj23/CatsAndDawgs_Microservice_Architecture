package com.ecom.order.controller;

import com.ecom.order.dao.cartDao.CartRequestDAO;
import com.ecom.order.exception.ApiResponse;
import com.ecom.order.exception.InsufficientStockQuantityException;
import com.ecom.order.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import com.ecom.order.modal.Cart;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.ecom.order.service.cartService.CartService;

import java.util.List;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<?> addProductToCart(@RequestHeader("X-User-ID") String userId, @RequestBody CartRequestDAO request) {
        try {
            boolean added = cartService.addToCart(userId, request);
            if (added) {
                return ResponseEntity.status(HttpStatus.CREATED).build();
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (ProductNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (InsufficientStockQuantityException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred.");
        }

    }

    @DeleteMapping("/remove")
    public ResponseEntity<ApiResponse<String>> removeFromCart(
            @RequestParam String userId,
            @RequestParam Long productId) {

        cartService.removeFromCart(userId, productId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(ApiResponse.success("modal.Cart updated successfully", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<List<Cart>> getCartDetails(@RequestHeader("X-User-ID") String id) {
        return ResponseEntity.ok(cartService.fetchCartDetails(Long.valueOf(id)));
    }
}

