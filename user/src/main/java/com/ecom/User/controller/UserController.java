package com.ecom.User.controller;

import com.ecom.User.dao.AddressRequestDAO;
import com.ecom.User.dao.UserRequestDAO;
import com.ecom.User.dao.UserResponseDAO;
import com.ecom.User.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
@Tag(
        name = "User Management",
        description = "APIs for managing user profiles and addresses"
)
public class UserController {

    private final UserService userService;


    @Operation(
            summary = "Get all active users",
            description = "Returns all users who are not inactive or permanently deleted."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Users retrieved successfully"
    )
    @GetMapping
    public ResponseEntity<List<UserResponseDAO>> getAllUsers() {

        return ResponseEntity.ok(
                userService.getAllUsers()
        );
    }


    @Operation(
            summary = "Get user by ID",
            description = "Returns profile details of a specific active user."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User found successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDAO> getUserDetails(

            @Parameter(
                    description = "User profile ID",
                    example = "1"
            )
            @PathVariable long id) {

        return ResponseEntity.ok(
                userService.getUserDetails(id)
        );
    }


    @Operation(
            summary = "Create a user profile",
            description = "Creates a user profile with optional address information."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User profile created successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "User profile already exists"
            )
    })
    @PostMapping
    public ResponseEntity<UserResponseDAO> createUser(

            @RequestBody @Valid UserRequestDAO request) {

        return ResponseEntity.ok(
                userService.createUser(request)
        );
    }


    @Operation(
            summary = "Update user profile",
            description = "Updates an existing active user's profile information."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "User updated successfully"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDAO> updateUser(

            @Parameter(
                    description = "User profile ID",
                    example = "1"
            )
            @PathVariable long id,

            @RequestBody @Valid UserRequestDAO request) {

        return ResponseEntity.ok(
                userService.updateUser(
                        id,
                        request
                )
        );
    }


    @Operation(
            summary = "Add address to user",
            description = "Adds a new address to an existing active user."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Address added successfully"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid address information"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @PatchMapping("/{id}/address")
    public ResponseEntity<UserResponseDAO> addAddress(

            @Parameter(
                    description = "User profile ID",
                    example = "1"
            )
            @PathVariable long id,

            @RequestBody @Valid AddressRequestDAO request) {

        return ResponseEntity.ok(
                userService.addAddress(
                        id,
                        request
                )
        );
    }


    @Operation(
            summary = "Soft delete user",
            description = "Marks a user as inactive without permanently deleting the profile."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "User successfully deactivated"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @PatchMapping("/{id}/soft-delete")
    public ResponseEntity<Void> softDeleteUser(

            @Parameter(
                    description = "User profile ID",
                    example = "1"
            )
            @PathVariable long id) {

        userService.softDeleteUser(id);

        return ResponseEntity.noContent().build();
    }


    @Operation(
            summary = "Restore user",
            description = "Restores an inactive user back to active status."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "User successfully restored"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @PatchMapping("/{id}/restore")
    public ResponseEntity<Void> restoreUser(

            @Parameter(
                    description = "User profile ID",
                    example = "1"
            )
            @PathVariable long id) {

        userService.restoreUser(id);

        return ResponseEntity.noContent().build();
    }


    @Operation(
            summary = "Permanently delete user",
            description = "Marks a user as permanently deleted."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "User permanently deleted"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "User not found"
            )
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(

            @Parameter(
                    description = "User profile ID",
                    example = "1"
            )
            @PathVariable long id) {

        userService.deleteUser(id);

        return ResponseEntity.noContent().build();
    }
}