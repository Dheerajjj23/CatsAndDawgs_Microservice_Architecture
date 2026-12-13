package com.ecom.order.service.orderService;


import com.ecom.order.dao.OrderItemsDAO.OrderItemsResponseDAO;
import com.ecom.order.dao.orderDao.OrderResponseDAO;
import com.ecom.order.exception.*;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import com.ecom.order.modal.Cart;
import com.ecom.order.modal.Order;
import com.ecom.order.modal.OrderItems;
import org.springframework.stereotype.Service;
import com.ecom.order.repository.OrderRepository;
import com.ecom.order.service.cartService.CartService;
import com.ecom.order.util.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService{

    private final CartService cartService;
    private final OrderRepository orderRepository;

    @Override
    @Transactional
    public Optional<OrderResponseDAO> createOrder(String userId) {
        //validate for cart items
        List<Cart> cartItems = cartService.fetchCartDetails(Long.valueOf(userId));
        if(cartItems.isEmpty()){
            return Optional.empty();
        }
//        boolean hasInvalidProduct = cartItems.stream()
//                .map(Cart::getProductId)
//                .anyMatch(product -> !product.isActive() || product.isDeleted());
//
//        if (hasInvalidProduct) {
//            // throw exception or return Optional.empty()
//            return Optional.empty();
//        }
        //validate for the user
//        Optional<User> userOptional = userRepository.findById(Long.valueOf(userId));
//        if(userOptional.isEmpty()){
//            // Handle user not found case
//            return Optional.empty();
//        }
//        if(userOptional.get().isSoftDeleted() || userOptional.get().isUserDeleted()){
//            // Handle inactive or deleted user case
//            return Optional.empty();
//        }
//        User user = userOptional.get();
//        //calculate total price
//        BigDecimal totalPrice = cartItems.stream()
//                .map(Cart:: getTotalPrice)
//                .reduce(BigDecimal.ZERO, BigDecimal::add);
        //create order
        BigDecimal totalPrice = cartItems.stream()
                .map(Cart::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        Order order = new Order();
        order.setUserId(Long.valueOf(userId));

        order.setAmount(totalPrice);
        List<OrderItems> orderItems = cartItems.stream()
                        .map(item -> new OrderItems(
                                null,
                                item.getProductId(),
                                item.getQuantity(),
                                item.getTotalPrice(),
                                order
                        )).toList();
        order.setOrderItems(orderItems);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        Order confirmedOrder = orderRepository.save(order);

        //clear the cart
        cartService.clearCart(userId);

        return Optional.of(mapToOrderResponse(confirmedOrder));
    }
    @Override
    @Transactional
    public boolean cancelOrder(String userId, Long orderId) {
//        User user = userRepository.findById(Long.valueOf(userId))
//                .orElseThrow(() -> new CustomerNotFoundException("User not found with id: " + userId));

        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("modal.Order not found with id: " + orderId));

        if (order.getOrderStatus() == OrderStatus.CANCELLED) {
            throw new OrderAlreadyCancelledException("modal.Order is already cancelled");
        }

        if (order.getOrderStatus() == OrderStatus.DELIVERED) {
            throw new OrderAlreadyDeliveredException("Delivered orders cannot be cancelled");
        }

        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setUpdateAt(LocalDateTime.now());
        orderRepository.save(order);
        return true;
    }

    @Override
    public Optional<OrderResponseDAO> getOrderDetails(String userId, Long orderId) {
//        User user = userRepository.findById(Long.valueOf(userId))
//                .orElseThrow(() -> new CustomerNotFoundException("User not found with id: " + userId));

        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("modal.Order not found with id: " + orderId));

        return Optional.of(mapToOrderResponse(order));
    }

    @Override
    public boolean returnOrder(String userId, Long orderId) {
//        User user = userRepository.findById(Long.valueOf(userId))
//                .orElseThrow(() -> new CustomerNotFoundException("User not found with id: " + userId));

        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new OrderNotFoundException("modal.Order not found with id: " + orderId));

        if (order.getOrderStatus() != OrderStatus.DELIVERED) {
            throw new OrderNotDeliveredException("Only delivered orders can be returned");
        }

        if (order.getOrderStatus() == OrderStatus.RETURNED) {
            throw new OrderAlreadyReturnedException("modal.Order has already been returned");
        }

        // Return window validation — only allow returns within 7 days of delivery
        if (order.getDeliveredAt() == null ||
                order.getDeliveredAt().plusDays(7).isBefore(LocalDateTime.now())) {
            throw new ReturnWindowExpiredException("Return window of 7 days has expired");
        }

        order.setOrderStatus(OrderStatus.RETURNED);
        order.setUpdateAt(LocalDateTime.now());
        orderRepository.save(order);
        return true;
    }

    private OrderResponseDAO mapToOrderResponse(Order confirmedOrder){
        List<OrderItemsResponseDAO> items = confirmedOrder.getOrderItems().stream()
                .map(item -> new OrderItemsResponseDAO(
                        item.getId(),
                        item.getProductId(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getPrice().multiply(new BigDecimal(item.getQuantity()))
                )).toList();

        return new OrderResponseDAO(
                confirmedOrder.getId(),      // long id
                items,                       // List<OrderItemsResponseDAO> orderItems
                confirmedOrder.getAmount(),  // BigDecimal amount
                confirmedOrder.getOrderStatus(), // OrderStatus orderStatus
                confirmedOrder.getCreatedAt()    // LocalDateTime createdAt
        );
}
}
