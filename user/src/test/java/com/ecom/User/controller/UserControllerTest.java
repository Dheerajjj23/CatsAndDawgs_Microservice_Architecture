package com.ecom.User.controller;

import com.ecom.User.dao.AddressRequestDAO;
import com.ecom.User.dao.UserRequestDAO;
import com.ecom.User.dao.UserResponseDAO;
import com.ecom.User.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JsonMapper jsonMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void getAllUsers_shouldReturnUsers() throws Exception {
        UserResponseDAO user = new UserResponseDAO();
        user.setId(1L);
        user.setAuthUserId(100L);
        user.setName("John Doe");
        user.setContactNumber("9876543210");

        when(userService.getAllUsers()).thenReturn(List.of(user));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].authUserId").value(100))
                .andExpect(jsonPath("$[0].name").value("John Doe"))
                .andExpect(jsonPath("$[0].contactNumber").value("9876543210"));

        verify(userService).getAllUsers();
    }

    @Test
    void getUserDetails_shouldReturnUser() throws Exception {
        UserResponseDAO user = new UserResponseDAO();
        user.setId(1L);
        user.setAuthUserId(100L);
        user.setName("John Doe");
        user.setContactNumber("9876543210");

        when(userService.getUserDetails(1L)).thenReturn(user);

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.authUserId").value(100))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.contactNumber").value("9876543210"));

        verify(userService).getUserDetails(1L);
    }

    @Test
    void createUser_shouldCreateUserSuccessfully() throws Exception {
        UserRequestDAO request = new UserRequestDAO();
        request.setAuthUserId(100L);
        request.setName("John Doe");
        request.setContactNumber("9876543210");

        UserResponseDAO response = new UserResponseDAO();
        response.setId(1L);
        response.setAuthUserId(100L);
        response.setName("John Doe");
        response.setContactNumber("9876543210");
        response.setMessage("User created successfully");

        when(userService.createUser(any(UserRequestDAO.class))).thenReturn(response);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.authUserId").value(100))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.contactNumber").value("9876543210"))
                .andExpect(jsonPath("$.message").value("User created successfully"));

        verify(userService).createUser(any(UserRequestDAO.class));
    }

    @Test
    void createUser_shouldCreateUserWithAddress() throws Exception {
        AddressRequestDAO address = new AddressRequestDAO();
        address.setCity("Delhi");
        address.setState("Delhi");
        address.setPincode(110001);
        address.setAddressLine1("123 Main Street");
        address.setAddressLine2("Near Metro");
        address.setShippingAddress(true);
        address.setBillingAddress(false);

        UserRequestDAO request = new UserRequestDAO();
        request.setAuthUserId(100L);
        request.setName("John Doe");
        request.setContactNumber("9876543210");
        request.setAddress(address);

        UserResponseDAO response = new UserResponseDAO();
        response.setId(1L);
        response.setAuthUserId(100L);
        response.setName("John Doe");
        response.setContactNumber("9876543210");
        response.setMessage("User created successfully");

        when(userService.createUser(any(UserRequestDAO.class))).thenReturn(response);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.authUserId").value(100))
                .andExpect(jsonPath("$.name").value("John Doe"))
                .andExpect(jsonPath("$.contactNumber").value("9876543210"));

        verify(userService).createUser(any(UserRequestDAO.class));
    }

    @Test
    void updateUser_shouldUpdateUserSuccessfully() throws Exception {
        UserRequestDAO request = new UserRequestDAO();
        request.setAuthUserId(100L);
        request.setName("John Updated");
        request.setContactNumber("9999999999");

        UserResponseDAO response = new UserResponseDAO();
        response.setId(1L);
        response.setAuthUserId(100L);
        response.setName("John Updated");
        response.setContactNumber("9999999999");
        response.setMessage("User updated successfully");

        when(userService.updateUser(eq(1L), any(UserRequestDAO.class))).thenReturn(response);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.authUserId").value(100))
                .andExpect(jsonPath("$.name").value("John Updated"))
                .andExpect(jsonPath("$.contactNumber").value("9999999999"));

        verify(userService).updateUser(eq(1L), any(UserRequestDAO.class));
    }

    @Test
    void addAddress_shouldAddAddressSuccessfully() throws Exception {
        AddressRequestDAO address = new AddressRequestDAO();
        address.setCity("Delhi");
        address.setState("Delhi");
        address.setPincode(110001);
        address.setAddressLine1("123 Main Street");
        address.setAddressLine2("Near Metro");
        address.setShippingAddress(true);
        address.setBillingAddress(false);

        UserResponseDAO response = new UserResponseDAO();
        response.setId(1L);
        response.setAuthUserId(100L);
        response.setName("John Doe");
        response.setContactNumber("9876543210");
        response.setMessage("Address added successfully");

        when(userService.addAddress(eq(1L), any(AddressRequestDAO.class))).thenReturn(response);

        mockMvc.perform(patch("/users/1/address")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonMapper.writeValueAsString(address)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Address added successfully"));

        verify(userService).addAddress(eq(1L), any(AddressRequestDAO.class));
    }

    @Test
    void softDeleteUser_shouldReturnNoContent() throws Exception {
        mockMvc.perform(patch("/users/1/soft-delete"))
                .andExpect(status().isNoContent());

        verify(userService).softDeleteUser(1L);
    }

    @Test
    void restoreUser_shouldReturnNoContent() throws Exception {
        mockMvc.perform(patch("/users/1/restore"))
                .andExpect(status().isNoContent());

        verify(userService).restoreUser(1L);
    }

    @Test
    void deleteUser_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());

        verify(userService).deleteUser(1L);
    }
}
