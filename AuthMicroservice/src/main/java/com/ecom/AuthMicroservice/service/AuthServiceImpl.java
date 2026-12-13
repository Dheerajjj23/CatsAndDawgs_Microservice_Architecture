package com.ecom.AuthMicroservice.service;

import com.ecom.AuthMicroservice.dao.AuthResponseDAO;
import com.ecom.AuthMicroservice.dao.LoginRequestDAO;
import com.ecom.AuthMicroservice.dao.LoginResponseDAO;
import com.ecom.AuthMicroservice.dao.SignupRequestDAO;
import com.ecom.AuthMicroservice.event.UserCreatedEvent;
import com.ecom.AuthMicroservice.exception.InvalidCredentialsException;
import com.ecom.AuthMicroservice.exception.UserAlreadyExistsException;
import com.ecom.AuthMicroservice.model.AuthUser;
import com.ecom.AuthMicroservice.model.Role;
import com.ecom.AuthMicroservice.repository.AuthUserRepository;
import com.ecom.AuthMicroservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String USER_CREATED_TOPIC = "user-created";

    private final AuthUserRepository authUserRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtService jwtService;

    private final KafkaTemplate<String, UserCreatedEvent> kafkaTemplate;

    @Override
    @Transactional
    public AuthResponseDAO signup(SignupRequestDAO request) {

        // ---------------------------------------------------------
        // 1. Validate username
        // ---------------------------------------------------------

        if (authUserRepository.existsByUsername(
                request.getUsername())) {

            throw new UserAlreadyExistsException(
                    "Username already exists"
            );
        }

        // ---------------------------------------------------------
        // 2. Validate email
        // ---------------------------------------------------------

        if (authUserRepository.existsByEmail(
                request.getEmail())) {

            throw new UserAlreadyExistsException(
                    "Email already exists"
            );
        }

        // ---------------------------------------------------------
        // 3. Validate password confirmation
        // ---------------------------------------------------------

        if (!request.getPassword()
                .equals(request.getConfirmPassword())) {

            throw new IllegalArgumentException(
                    "Passwords do not match"
            );
        }

        // ---------------------------------------------------------
        // 4. Create AuthUser
        // ---------------------------------------------------------

        AuthUser authUser = new AuthUser();

        authUser.setUsername(
                request.getUsername()
        );

        authUser.setPassword(
                passwordEncoder.encode(
                        request.getPassword()
                )
        );

        authUser.setEmail(
                request.getEmail()
        );

        authUser.setRole(
                Role.USER
        );

        authUser.setEnabled(true);

        // ---------------------------------------------------------
        // 5. Save authentication data
        // ---------------------------------------------------------

        AuthUser savedUser =
                authUserRepository.save(authUser);

        // ---------------------------------------------------------
        // 6. Create event for UserMicroservice
        //
        // IMPORTANT:
        // Email is NOT included.
        //
        // Auth owns:
        // username
        // password
        // email
        // role
        //
        // User owns:
        // name
        // contactNumber
        // address
        // ---------------------------------------------------------

        UserCreatedEvent event =
                new UserCreatedEvent(
                        savedUser.getId(),
                        request.getName(),
                        request.getContactNumber()
                );

        // ---------------------------------------------------------
        // 7. Publish event
        // ---------------------------------------------------------

        kafkaTemplate.send(
                USER_CREATED_TOPIC,
                String.valueOf(savedUser.getId()),
                event
        );

        // ---------------------------------------------------------
        // 8. Return Auth response
        // ---------------------------------------------------------

        return new AuthResponseDAO(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getRole(),
                "User registered successfully"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponseDAO login(
            LoginRequestDAO request) {

        // ---------------------------------------------------------
        // 1. Find AuthUser
        // ---------------------------------------------------------

        AuthUser user =
                authUserRepository
                        .findByUsername(
                                request.getUsername()
                        )
                        .orElseThrow(
                                () -> new InvalidCredentialsException(
                                        "Invalid username or password"
                                )
                        );

        // ---------------------------------------------------------
        // 2. Check account status
        // ---------------------------------------------------------

        if (!user.isEnabled()) {

            throw new InvalidCredentialsException(
                    "User account is disabled"
            );
        }

        // ---------------------------------------------------------
        // 3. Verify password
        // ---------------------------------------------------------

        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPassword())) {

            throw new InvalidCredentialsException(
                    "Invalid username or password"
            );
        }

        // ---------------------------------------------------------
        // 4. Generate JWT
        // ---------------------------------------------------------

        String token =
                jwtService.generateToken(user);

        // ---------------------------------------------------------
        // 5. Return response
        // ---------------------------------------------------------

        return new LoginResponseDAO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                token,
                "Login successful"
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuthResponseDAO> getAllUsers() {

        return authUserRepository.findAll()
                .stream()
                .filter(AuthUser::isEnabled)
                .map(this::buildAuthResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponseDAO getUserById(Long id) {

        AuthUser user =
                authUserRepository
                        .findById(id)
                        .orElseThrow(
                                () -> new IllegalArgumentException(
                                        "User not found with ID: " + id
                                )
                        );

        if (!user.isEnabled()) {

            throw new InvalidCredentialsException(
                    "User account is disabled"
            );
        }

        return buildAuthResponse(user);
    }

    private AuthResponseDAO buildAuthResponse(
            AuthUser user) {

        return new AuthResponseDAO(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                "User retrieved successfully"
        );
    }
}