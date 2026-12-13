package com.ecom.order.service.cartService;


import com.ecom.order.dao.cartDao.CartRequestDAO;
import com.ecom.order.modal.Cart;

import java.util.List;

public interface CartService {
    public boolean addToCart(String id, CartRequestDAO request);

    boolean removeFromCart(String userId, Long productId);

    List<Cart> fetchCartDetails(Long userId);

    void clearCart(String userId);
}
