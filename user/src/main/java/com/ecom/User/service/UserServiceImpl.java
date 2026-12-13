package com.ecom.User.service;

import com.ecom.User.dao.AddressRequestDAO;
import com.ecom.User.dao.AddressResponseDAO;
import com.ecom.User.dao.UserRequestDAO;
import com.ecom.User.dao.UserResponseDAO;
import com.ecom.User.event.UserCreatedEvent;
import com.ecom.User.exception.CustomerNotFoundException;
import com.ecom.User.exception.UserAlreadyActiveException;
import com.ecom.User.exception.UserAlreadyDeletedException;
import com.ecom.User.exception.UserInactiveException;
import com.ecom.User.modal.Address;
import com.ecom.User.modal.User;
import com.ecom.User.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;


    // =========================================================
    // CREATE USER
    // =========================================================

    @Override
    @Transactional
    public UserResponseDAO createUser(
            UserRequestDAO request) {

        /*
         * This method is for direct/admin/profile creation.
         *
         * Normal signup should NOT call this endpoint.
         * Normal signup:
         *
         * AuthService
         *      ↓
         * Kafka
         *      ↓
         * createUserFromEvent()
         */

        if (userRepository.existsByAuthUserId(
                request.getAuthUserId())) {

            User existing = userRepository.findByAuthUserId(request.getAuthUserId())
                    .orElseThrow(() -> new IllegalStateException("Inconsistent user state"));

            return buildUserResponse(
                    existing,
                    "User profile already exists for Auth User ID: " + request.getAuthUserId()
            );
        }

        User user = new User();

        user.setAuthUserId(
                request.getAuthUserId()
        );

        user.setName(
                request.getName()
        );

        user.setContactNumber(
                request.getContactNumber()
        );

        user.setCreatedAt(
                LocalDateTime.now()
        );

        if (request.getAddress() != null) {

            Address address =
                    buildAddress(request.getAddress());

            address.setUser(user);

            user.getAddress().add(address);
        }

        User savedUser =
                userRepository.save(user);

        return buildUserResponse(
                savedUser,
                "User created successfully"
        );
    }


    // =========================================================
    // GET USER
    // =========================================================

    @Override
    @Transactional
    public UserResponseDAO getUserDetails(long id) {

        User user = getUserById(id);

        validateUserActive(user);

        return buildUserResponse(
                user,
                null
        );
    }


    // =========================================================
    // UPDATE USER
    // =========================================================

    @Override
    @Transactional
    public UserResponseDAO updateUser(
            long id,
            UserRequestDAO updateRequest) {

        User user = getUserById(id);

        validateUserActive(user);

        /*
         * authUserId should not normally change.
         *
         * The relationship between User and AuthUser
         * is established during creation.
         */
        if (!user.getAuthUserId()
                .equals(updateRequest.getAuthUserId())) {

            throw new IllegalArgumentException(
                    "Auth User ID cannot be changed"
            );
        }

        user.setName(
                updateRequest.getName()
        );

        user.setContactNumber(
                updateRequest.getContactNumber()
        );

        user.setUpdatedAt(
                LocalDateTime.now()
        );

        User savedUser =
                userRepository.save(user);

        return buildUserResponse(
                savedUser,
                "User updated successfully"
        );
    }


    // =========================================================
    // ADD ADDRESS
    // =========================================================

    @Override
    @Transactional
    public UserResponseDAO addAddress(
            long id,
            AddressRequestDAO request) {

        User user = getUserById(id);

        validateUserActive(user);

        Address address =
                buildAddress(request);

        address.setUser(user);

        if (user.getAddress() == null) {
            user.setAddress(new ArrayList<>());
        }

        user.getAddress().add(address);

        user.setUpdatedAt(
                LocalDateTime.now()
        );

        User savedUser =
                userRepository.save(user);

        return buildUserResponse(
                savedUser,
                "Address added successfully"
        );
    }


    // =========================================================
    // SOFT DELETE
    // =========================================================

    @Override
    @Transactional
    public void softDeleteUser(long id) {

        User user = getUserById(id);

        if (user.isUserDeleted()) {

            throw new UserAlreadyDeletedException(
                    "User is permanently deleted"
            );
        }

        if (user.isSoftDeleted()) {

            throw new UserInactiveException(
                    "User is already inactive"
            );
        }

        user.setInActiveAt(
                LocalDateTime.now()
        );

        user.setUpdatedAt(
                LocalDateTime.now()
        );

        userRepository.save(user);
    }


    // =========================================================
    // PERMANENT DELETE
    // =========================================================

    @Override
    @Transactional
    public void deleteUser(long id) {

        User user = getUserById(id);

        if (user.isUserDeleted()) {

            throw new UserAlreadyDeletedException(
                    "User is already permanently deleted"
            );
        }

        user.setDeletedAt(
                LocalDateTime.now()
        );

        user.setUpdatedAt(
                LocalDateTime.now()
        );

        userRepository.save(user);
    }


    // =========================================================
    // RESTORE
    // =========================================================

    @Override
    @Transactional
    public void restoreUser(long id) {

        User user = getUserById(id);

        if (user.isUserDeleted()) {

            throw new UserAlreadyDeletedException(
                    "User is permanently deleted and cannot be restored"
            );
        }

        if (!user.isSoftDeleted()) {

            throw new UserAlreadyActiveException(
                    "User is already active"
            );
        }

        user.setInActiveAt(null);

        user.setUpdatedAt(
                LocalDateTime.now()
        );

        userRepository.save(user);
    }


    // =========================================================
    // GET ALL ACTIVE USERS
    // =========================================================

    @Override
    @Transactional
    public List<UserResponseDAO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .filter(user ->
                        !user.isSoftDeleted()
                                && !user.isUserDeleted()
                )
                .map(user ->
                        buildUserResponse(
                                user,
                                null
                        )
                )
                .toList();
    }


    // =========================================================
    // CREATE USER FROM KAFKA EVENT
    // =========================================================

    @Override
    @Transactional
    public void createUserFromEvent(
            UserCreatedEvent event) {

        if (event == null) {

            throw new IllegalArgumentException(
                    "UserCreatedEvent cannot be null"
            );
        }

        if (event.getAuthUserId() == null) {

            throw new IllegalArgumentException(
                    "Auth User ID cannot be null"
            );
        }

        /*
         * IMPORTANT:
         *
         * Kafka can potentially deliver the same event
         * more than once.
         *
         * Therefore this check makes the consumer
         * idempotent.
         */

        if (userRepository.existsByAuthUserId(
                event.getAuthUserId())) {

            return;
        }

        User user = new User();

        /*
         * ID belongs to UserMicroservice.
         */
        user.setAuthUserId(
                event.getAuthUserId()
        );

        user.setName(
                event.getName()
        );

        user.setContactNumber(
                event.getContactNumber()
        );

        user.setCreatedAt(
                LocalDateTime.now()
        );

        userRepository.save(user);
    }


    // =========================================================
    // FIND USER
    // =========================================================

    private User getUserById(long id) {

        return userRepository
                .findById(id)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "User not found with ID: " + id
                        )
                );
    }


    // =========================================================
    // VALIDATE USER
    // =========================================================

    private void validateUserActive(
            User user) {

        if (user.isUserDeleted()) {

            throw new UserAlreadyDeletedException(
                    "User is permanently deleted"
            );
        }

        if (user.isSoftDeleted()) {

            throw new UserInactiveException(
                    "User is inactive"
            );
        }
    }


    // =========================================================
    // BUILD ADDRESS
    // =========================================================

    private Address buildAddress(
            AddressRequestDAO request) {

        if (request == null) {

            throw new IllegalArgumentException(
                    "Address details must be provided"
            );
        }

        Address address = new Address();

        address.setCity(
                request.getCity()
        );

        address.setState(
                request.getState()
        );

        address.setPincode(
                request.getPincode()
        );

        address.setAddressLine1(
                request.getAddressLine1()
        );

        address.setAddressLine2(
                request.getAddressLine2()
        );

        address.setShippingAddress(
                request.isShippingAddress()
        );

        address.setBillingAddress(
                request.isBillingAddress()
        );

        return address;
    }


    // =========================================================
    // BUILD USER RESPONSE
    // =========================================================

    private UserResponseDAO buildUserResponse(
            User user,
            String message) {

        UserResponseDAO response =
                new UserResponseDAO();

        response.setId(
                user.getId()
        );

        response.setAuthUserId(
                user.getAuthUserId()
        );

        response.setName(
                user.getName()
        );

        response.setContactNumber(
                user.getContactNumber()
        );

        response.setMessage(
                message
        );

        List<AddressResponseDAO> addresses =
                user.getAddress()
                        .stream()
                        .map(this::buildAddressResponse)
                        .toList();

        response.setAddresses(
                addresses
        );

        return response;
    }


    // =========================================================
    // BUILD ADDRESS RESPONSE
    // =========================================================

    private AddressResponseDAO buildAddressResponse(
            Address address) {

        AddressResponseDAO response =
                new AddressResponseDAO();

        response.setAddressId(
                address.getAddressId()
        );

        response.setCity(
                address.getCity()
        );

        response.setState(
                address.getState()
        );

        response.setPincode(
                address.getPincode()
        );

        response.setAddressLine1(
                address.getAddressLine1()
        );

        response.setAddressLine2(
                address.getAddressLine2()
        );

        response.setShippingAddress(
                address.isShippingAddress()
        );

        response.setBillingAddress(
                address.isBillingAddress()
        );

        return response;
    }
}