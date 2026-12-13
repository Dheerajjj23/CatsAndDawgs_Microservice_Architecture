package com.ecom.User.service;

import com.ecom.User.dao.AddressRequestDAO;
import com.ecom.User.dao.UserRequestDAO;
import com.ecom.User.dao.UserResponseDAO;
import com.ecom.User.event.UserCreatedEvent;

import java.util.List;

public interface UserService {

    UserResponseDAO createUser(UserRequestDAO request);

    UserResponseDAO getUserDetails(long id);

    UserResponseDAO updateUser(
            long id,
            UserRequestDAO updateRequest
    );

    UserResponseDAO addAddress(
            long id,
            AddressRequestDAO request
    );

    void createUserFromEvent(UserCreatedEvent event);

    void deleteUser(long id);

    void softDeleteUser(long id);

    void restoreUser(long id);

    List<UserResponseDAO> getAllUsers();
}