package com.ecom.order.service;

import com.ecom.order.dao.orderDao.OrderResponseDAO;
import com.ecom.order.exception.OrderNotDeliveredException;
import com.ecom.order.modal.Cart;
import com.ecom.order.modal.Order;
import com.ecom.order.modal.OrderItems;
import com.ecom.order.repository.OrderRepository;
import com.ecom.order.service.cartService.CartService;
import com.ecom.order.service.orderService.OrderServiceImpl;
import com.ecom.order.util.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private CartService cartService;

    @Mock
    private OrderRepository orderRepository;

    private OrderServiceImpl orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderServiceImpl(cartService, orderRepository);
    }

    @Test
    void createOrder_shouldCreateOrderAndClearCart() {
        Cart cartItem = new Cart();
        cartItem.setId(1L);
        cartItem.setUserId(10L);
        cartItem.setProductId(20L);
        cartItem.setQuantity(2);
        cartItem.setTotalPrice(new BigDecimal("150.00"));

        when(cartService.fetchCartDetails(10L)).thenReturn(List.of(cartItem));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(101L);
            savedOrder.setCreatedAt(LocalDateTime.now());
            return savedOrder;
        });

        Optional<OrderResponseDAO> response = orderService.createOrder("10");

        assertTrue(response.isPresent());
        assertEquals(101L, response.get().getId());
        assertEquals(new BigDecimal("150.00"), response.get().getAmount());
        assertEquals(OrderStatus.CONFIRMED, response.get().getOrderStatus());
        assertEquals(1, response.get().getOrderItems().size());

        verify(cartService).fetchCartDetails(10L);
        verify(orderRepository).save(any(Order.class));
        verify(cartService).clearCart("10");
    }

    @Test
    void getOrderDetails_shouldReturnOrderForMatchingUser() {
        Order order = buildOrder();
        when(orderRepository.findByIdAndUserId(1L, "10")).thenReturn(Optional.of(order));

        Optional<OrderResponseDAO> response = orderService.getOrderDetails("10", 1L);

        assertTrue(response.isPresent());
        assertEquals(1L, response.get().getId());
        assertEquals(OrderStatus.CONFIRMED, response.get().getOrderStatus());
        assertEquals(new BigDecimal("300.00"), response.get().getAmount());
    }

    @Test
    void cancelOrder_shouldCancelConfirmedOrder() {
        Order order = buildOrder();
        order.setOrderStatus(OrderStatus.CONFIRMED);
        when(orderRepository.findByIdAndUserId(1L, "10")).thenReturn(Optional.of(order));

        boolean cancelled = orderService.cancelOrder("10", 1L);

        assertTrue(cancelled);
        assertEquals(OrderStatus.CANCELLED, order.getOrderStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void returnOrder_shouldReturnDeliveredOrderWithinWindow() {
        Order order = buildOrder();
        order.setOrderStatus(OrderStatus.DELIVERED);
        order.setDeliveredAt(LocalDateTime.now().minusDays(2));
        when(orderRepository.findByIdAndUserId(1L, "10")).thenReturn(Optional.of(order));

        boolean returned = orderService.returnOrder("10", 1L);

        assertTrue(returned);
        assertEquals(OrderStatus.RETURNED, order.getOrderStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void returnOrder_shouldThrowWhenOrderIsNotDelivered() {
        Order order = buildOrder();
        order.setOrderStatus(OrderStatus.CONFIRMED);
        when(orderRepository.findByIdAndUserId(1L, "10")).thenReturn(Optional.of(order));

        OrderNotDeliveredException exception = assertThrows(OrderNotDeliveredException.class,
                () -> orderService.returnOrder("10", 1L));

        assertEquals("Only delivered orders can be returned", exception.getMessage());
    }

    private Order buildOrder() {
        Order order = new Order();
        order.setId(1L);
        order.setUserId(10L);
        order.setAmount(new BigDecimal("300.00"));
        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setCreatedAt(LocalDateTime.now().minusDays(1));

        OrderItems item = new OrderItems();
        item.setId(7L);
        item.setProductId(20L);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("150.00"));
        item.setOrder(order);

        order.setOrderItems(List.of(item));
        return order;
    }
}
