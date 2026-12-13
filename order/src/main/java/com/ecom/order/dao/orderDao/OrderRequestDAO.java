package com.ecom.order.dao.orderDao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.ecom.order.modal.OrderItems;
import com.ecom.order.util.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestDAO {

    private String userId;
    private List<OrderItems> orderItems;
    private BigDecimal amount;
    private OrderStatus orderStatus = OrderStatus.PENDING;
}
