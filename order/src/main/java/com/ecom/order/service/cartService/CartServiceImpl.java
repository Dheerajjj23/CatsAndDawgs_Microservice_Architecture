package com.ecom.order.service.cartService;

import com.ecom.order.clients.ProductServiceClient;
import com.ecom.order.dao.cartDao.CartRequestDAO;
import com.ecom.order.dao.productDto.ProductResponseDAO;
import com.ecom.order.exception.CartItemNotFoundException;
import com.ecom.order.exception.ProductNotFoundException;
import lombok.RequiredArgsConstructor;
import com.ecom.order.modal.Cart;
import org.springframework.stereotype.Service;
import com.ecom.order.repository.CartRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService{

    private final CartRepository cartRepository;
    private final ProductServiceClient productServiceClient;

    @Override
    public boolean addToCart(String userId, CartRequestDAO request) {
        ProductResponseDAO product = productServiceClient.getProductDetails(Long.valueOf(request.getProductId()));
        if(product == null){
            return false;
        }
        if(product.getQuantity()< request.getQuantity()){
            throw new ProductNotFoundException("Product is not available");
        }

//        Product productToAdd = product.get();
//
//        if(productToAdd.getQuantity() == 0){
//            throw new InsufficientStockQuantityException("Product is out of stock");
//        }
//
//        if(productToAdd.getQuantity() < request.getQuantity()){
//            throw new InsufficientStockQuantityException("Requested quantity exceeds available stock");
//        }
//
//        Optional<User> user = userRepository.findById(Long.valueOf(id));
//
//        if(user.isEmpty()){
//            return false;
//        }
//        User userToAdd = user.get();

        Cart existingCartItem = cartRepository.findByUserIdAndProductId(userId, request.getProductId());

        if(existingCartItem != null){
            //Updating the quantity of the existing cart item
            // TODO: Integrate with product service to validate stock quantity
            existingCartItem.setQuantity(existingCartItem.getQuantity() + request.getQuantity());
            existingCartItem.setTotalPrice(BigDecimal.valueOf(1000.00));
            existingCartItem.setUpdatedAt(LocalDateTime.now());
            cartRepository.save(existingCartItem);
        }
        else{
            //Creating a new cart item
            Cart newCartItem = new Cart();
            newCartItem.setUserId(Long.valueOf(userId));
            newCartItem.setProductId(Long.valueOf(request.getProductId()));
            newCartItem.setQuantity(request.getQuantity());
//            newCartItem.setTotalPrice(productToAdd.getPrice().multiply(BigDecimal.valueOf(request.getQuantity())));
            newCartItem.setTotalPrice(BigDecimal.valueOf(1000.00));
            newCartItem.setCreatedAt(LocalDateTime.now());
            newCartItem.setUpdatedAt(LocalDateTime.now());
            cartRepository.save(newCartItem);
        }
        return true;
   }

    @Override
    public boolean removeFromCart(String userId, Long productId) {

//        User userToRemove = userRepository.findById(Long.valueOf(userId))
//                .orElseThrow(() -> new CustomerNotFoundException("User not found with id: " + userId));
//
//        Product productToRemove = productRepository.findById(productId)
//                .orElseThrow(() -> new ProductNotFoundException("Product not found with id: " + productId));

        Cart existingCartItem = cartRepository.findByUserIdAndProductIdAndDeletedAtIsNull(userId, String.valueOf(productId));

        if (existingCartItem == null) {
            throw new CartItemNotFoundException("Product is not in the cart");
        }

        if (existingCartItem.getQuantity() > 1) {
            existingCartItem.setQuantity(existingCartItem.getQuantity() - 1);
            existingCartItem.setTotalPrice(BigDecimal.valueOf(1000.00));
//            existingCartItem.setTotalPrice(productIdToRemove.getPrice().multiply(BigDecimal.valueOf(existingCartItem.getQuantity())));
            existingCartItem.setUpdatedAt(LocalDateTime.now());
        } else {
            existingCartItem.setDeletedAt(LocalDateTime.now());
            existingCartItem.setUpdatedAt(LocalDateTime.now());
        }

        cartRepository.save(existingCartItem); // ✅ single save handles both branches
        return true;
    }

    @Override
    public List<Cart> fetchCartDetails(Long userId) {
//        User user = userRepository.findById(userId)
//                .orElseThrow(() -> new CustomerNotFoundException("User not found with id: " + userId));

        return cartRepository.findByUserIdAndDeletedAtIsNull(String.valueOf(userId));
    }

    @Override
    public void clearCart(String userId) {
//        User user = userRepository.findById(Long.valueOf(userId))
//                .orElseThrow(() -> new CustomerNotFoundException("User not found with id: " + userId));

        cartRepository.deleteByUserId(userId);

    }
}
