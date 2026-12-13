package com.ecom.order.dao.cartDao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartResponseDAO {
    private Long productId;
    private Integer quantity;
}
