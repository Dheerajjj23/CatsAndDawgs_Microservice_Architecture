package com.ecom.order.dao.productDto;

import com.ecom.order.dao.categoryDto.CategoryRequestDAO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponseDAO {

    private long id;
    private String productName;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private String imageUrl;
    private String size;
    private String colour;
    private CategoryRequestDAO categoryRequestDAO;
}
