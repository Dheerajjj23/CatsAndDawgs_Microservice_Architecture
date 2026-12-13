package com.ecom.order.dao.orderDao;

import com.ecom.order.dao.OrderItemsDAO.OrderItemsResponseDAO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.ecom.order.util.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDAO {
    private long id;
    private List<OrderItemsResponseDAO> orderItems;
    private BigDecimal amount;
    private OrderStatus orderStatus;
    private LocalDateTime createdAt;
}
