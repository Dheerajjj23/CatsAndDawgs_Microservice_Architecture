package com.ecom.User.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI userMicroserviceOpenAPI() {

        return new OpenAPI()
                .info(
                        new Info()
                                .title("Cats & Dawgs - User Microservice API")
                                .description(
                                        "REST APIs for managing users, " +
                                                "addresses and user lifecycle."
                                )
                                .version("1.0.0")
                                .contact(
                                        new Contact()
                                                .name("Cats & Dawgs")
                                )
                );
    }
}