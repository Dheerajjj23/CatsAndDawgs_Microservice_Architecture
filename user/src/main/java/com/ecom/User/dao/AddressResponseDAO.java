package com.ecom.User.dao;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressResponseDAO {

    private long addressId;

    private String city;

    private String state;

    private int pincode;

    private String addressLine1;

    private String addressLine2;

    private boolean shippingAddress;

    private boolean billingAddress;
}