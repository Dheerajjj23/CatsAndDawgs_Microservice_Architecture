package com.ecom.User.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDAO {

    private long id;

    private Long authUserId;

    private String name;

    private String contactNumber;

    private List<AddressResponseDAO> addresses;

    private String message;
}