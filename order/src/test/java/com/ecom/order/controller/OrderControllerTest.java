package com.ecom.order.controller;

import com.ecom.order.dao.OrderItemsDAO.OrderItemsResponseDAO;
import com.ecom.order.dao.orderDao.OrderResponseDAO;
import com.ecom.order.service.orderService.OrderService;
import com.ecom.order.util.OrderStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void createOrder_shouldReturnCreatedOrder() throws Exception {
        OrderResponseDAO response = buildOrderResponse();
        when(orderService.createOrder("10")).thenReturn(Optional.of(response));

        mockMvc.perform(post("/orders")
                        .header("X-User-Id", "10")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.amount").value(300.00))
                .andExpect(jsonPath("$.orderStatus").value("CONFIRMED"));

        verify(orderService).createOrder("10");
    }

    @Test
    void getOrderDetails_shouldReturnOrder() throws Exception {
        OrderResponseDAO response = buildOrderResponse();
        when(orderService.getOrderDetails("10", 1L)).thenReturn(Optional.of(response));

        mockMvc.perform(get("/orders/1/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.orderStatus").value("CONFIRMED"))
                .andExpect(jsonPath("$.amount").value(300.00));

        verify(orderService).getOrderDetails("10", 1L);
    }

    @Test
    void cancelOrder_shouldReturnSuccessMessage() throws Exception {
        when(orderService.cancelOrder("10", 1L)).thenReturn(true);

        mockMvc.perform(patch("/orders/cancel/1/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("modal.Order cancelled successfully."));

        verify(orderService).cancelOrder("10", 1L);
    }

    @Test
    void returnOrder_shouldReturnSuccessMessage() throws Exception {
        when(orderService.returnOrder("10", 1L)).thenReturn(true);

        mockMvc.perform(patch("/orders/return/1/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("modal.Order return initiated successfully."));

        verify(orderService).returnOrder("10", 1L);
    }

    private OrderResponseDAO buildOrderResponse() {
        OrderItemsResponseDAO item = new OrderItemsResponseDAO();
        item.setId(7L);
        item.setProductId(20L);
        item.setQuantity(2);
        item.setPrice(new BigDecimal("150.00"));
        item.setTotal(new BigDecimal("300.00"));

        return new OrderResponseDAO(
                1L,
                List.of(item),
                new BigDecimal("300.00"),
                OrderStatus.CONFIRMED,
                LocalDateTime.now()
        );
    }
}
