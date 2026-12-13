package com.ecom.User.dao;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRequestDAO {

    @NotNull(message = "Auth user ID is required")
    private Long authUserId;

    @NotBlank(message = "Name is required")
    private String name;

    private String contactNumber;

    @Valid
    private AddressRequestDAO address;
}