package com.ecom.order.dao.categoryDto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponseDAO {
    private Long id;
    private String name;
    private String description;
}
