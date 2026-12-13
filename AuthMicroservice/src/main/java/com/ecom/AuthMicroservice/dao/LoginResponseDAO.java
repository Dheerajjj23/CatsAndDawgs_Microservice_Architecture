package com.ecom.AuthMicroservice.dao;

import com.ecom.AuthMicroservice.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginResponseDAO {

    private Long authUserId;

    private String username;

    private Role role;

    private String token;

    private String message;
}