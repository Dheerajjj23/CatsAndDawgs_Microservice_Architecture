package com.ecom.order.dao.cartDao;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartRequestDAO {


    private String productId;

    private Integer quantity;
    //Size and colour properties will be handled by the product itself
//    private String size;
}
