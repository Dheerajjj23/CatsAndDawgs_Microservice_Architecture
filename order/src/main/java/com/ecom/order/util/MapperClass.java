package com.ecom.order.util;

import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

@Component
public class MapperClass extends ModelMapper {

    @Bean
    public ModelMapper getMapper(){
        return new ModelMapper();
    }
}
