package com.ecom.order.clients;

import com.ecom.order.dao.productDto.ProductResponseDAO;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;
import org.springframework.web.service.annotation.HttpExchange;

@HttpExchange
public interface ProductServiceClient {

    @GetExchange("/api/v1/product/{id}")
    ProductResponseDAO getProductDetails(@PathVariable("id") Long id);
}
