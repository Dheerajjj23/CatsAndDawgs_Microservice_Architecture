package com.ecom.order.dao.productDto;
import com.ecom.order.dao.categoryDto.CategoryRequestDAO;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequestDAO {
    @NotBlank(message = "Product name is required")
    private String productName;
    private String description;
    private BigDecimal price;
    private Integer quantity;
    private String imageUrl;
    private String size;
    private String colour;
    private CategoryRequestDAO categoryRequestDAO;
}
