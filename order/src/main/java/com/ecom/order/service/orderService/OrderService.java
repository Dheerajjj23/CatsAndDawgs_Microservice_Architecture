package com.ecom.order.service.orderService;


import com.ecom.order.dao.orderDao.OrderResponseDAO;

import java.util.Optional;

public interface OrderService {
    Optional<OrderResponseDAO> createOrder(String userId);
    boolean cancelOrder(String userId, Long orderId);
    Optional<OrderResponseDAO> getOrderDetails(String userId, Long orderId);
    boolean returnOrder(String userId, Long orderId);
}
