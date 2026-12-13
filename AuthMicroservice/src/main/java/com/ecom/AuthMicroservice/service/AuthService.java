package com.ecom.AuthMicroservice.service;

import com.ecom.AuthMicroservice.dao.AuthResponseDAO;
import com.ecom.AuthMicroservice.dao.LoginRequestDAO;
import com.ecom.AuthMicroservice.dao.LoginResponseDAO;
import com.ecom.AuthMicroservice.dao.SignupRequestDAO;

import java.util.List;

public interface AuthService {

    AuthResponseDAO signup(SignupRequestDAO request);

    LoginResponseDAO login(LoginRequestDAO request);

    List<AuthResponseDAO> getAllUsers();

    AuthResponseDAO getUserById(Long id);
}