package com.ecom.order.repository;

import com.ecom.order.modal.Cart;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Cart findByUserIdAndProductId(String userId, String productId);

    Cart findByUserIdAndProductIdAndDeletedAtIsNull(String userId, String productId);

    List<Cart> findByUserIdAndDeletedAtIsNull(String userId);

    List<Cart> findByUserId(String userId);

    void deleteByUserId(String userId);
}
