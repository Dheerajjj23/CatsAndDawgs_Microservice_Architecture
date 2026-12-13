package com.ecom.User.service;

import com.ecom.User.dao.AddressRequestDAO;
import com.ecom.User.dao.UserRequestDAO;
import com.ecom.User.dao.UserResponseDAO;
import com.ecom.User.event.UserCreatedEvent;
import com.ecom.User.exception.CustomerNotFoundException;
import com.ecom.User.exception.UserAlreadyActiveException;
import com.ecom.User.exception.UserAlreadyDeletedException;
import com.ecom.User.exception.UserInactiveException;
import com.ecom.User.modal.User;
import com.ecom.User.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserRequestDAO userRequest;
    private AddressRequestDAO addressRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setAuthUserId(100L);
        user.setName("John Doe");
        user.setContactNumber("9876543210");
        user.setCreatedAt(LocalDateTime.now());
        user.setAddress(new ArrayList<>());

        userRequest = new UserRequestDAO();
        userRequest.setAuthUserId(100L);
        userRequest.setName("John Doe");
        userRequest.setContactNumber("9876543210");

        addressRequest = new AddressRequestDAO();
        addressRequest.setCity("Delhi");
        addressRequest.setState("Delhi");
        addressRequest.setPincode(110001);
        addressRequest.setAddressLine1("123 Main Street");
        addressRequest.setAddressLine2("Near Metro Station");
        addressRequest.setShippingAddress(true);
        addressRequest.setBillingAddress(false);
    }

    @Test
    void createUser_shouldCreateUserSuccessfully() {
        when(userRepository.existsByAuthUserId(100L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        UserResponseDAO response = userService.createUser(userRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(100L, response.getAuthUserId());
        assertEquals("John Doe", response.getName());
        assertEquals("9876543210", response.getContactNumber());
        assertEquals("User created successfully", response.getMessage());
        assertNotNull(response.getAddresses());
        assertTrue(response.getAddresses().isEmpty());

        verify(userRepository).existsByAuthUserId(100L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void createUser_shouldThrowWhenAuthUserProfileAlreadyExists() {
        when(userRepository.existsByAuthUserId(100L)).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUser(userRequest)
        );

        assertEquals("User profile already exists for Auth User ID: 100", exception.getMessage());
        verify(userRepository).existsByAuthUserId(100L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUser_shouldCreateUserWithAddress() {
        userRequest.setAddress(addressRequest);
        when(userRepository.existsByAuthUserId(100L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User savedUser = invocation.getArgument(0);
            savedUser.setId(1L);
            return savedUser;
        });

        UserResponseDAO response = userService.createUser(userRequest);

        assertNotNull(response);
        assertEquals(1, response.getAddresses().size());
        assertEquals("Delhi", response.getAddresses().get(0).getCity());
        assertEquals("Delhi", response.getAddresses().get(0).getState());
        assertEquals(110001, response.getAddresses().get(0).getPincode());
        assertEquals("123 Main Street", response.getAddresses().get(0).getAddressLine1());
        assertEquals("Near Metro Station", response.getAddresses().get(0).getAddressLine2());
        assertTrue(response.getAddresses().get(0).isShippingAddress());
        assertFalse(response.getAddresses().get(0).isBillingAddress());

        verify(userRepository).save(any(User.class));
    }

    @Test
    void getUserDetails_shouldReturnUserSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDAO response = userService.getUserDetails(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(100L, response.getAuthUserId());
        assertEquals("John Doe", response.getName());
        assertEquals("9876543210", response.getContactNumber());
        assertNull(response.getMessage());

        verify(userRepository).findById(1L);
    }

    @Test
    void getUserDetails_shouldThrowCustomerNotFoundException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        CustomerNotFoundException exception = assertThrows(
                CustomerNotFoundException.class,
                () -> userService.getUserDetails(1L)
        );

        assertEquals("User not found with ID: 1", exception.getMessage());
        verify(userRepository).findById(1L);
    }

    @Test
    void getUserDetails_shouldThrowUserInactiveException() {
        user.setInActiveAt(LocalDateTime.now());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserInactiveException exception = assertThrows(
                UserInactiveException.class,
                () -> userService.getUserDetails(1L)
        );

        assertEquals("User is inactive", exception.getMessage());
    }

    @Test
    void getUserDetails_shouldThrowUserAlreadyDeletedException() {
        user.setDeletedAt(LocalDateTime.now());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserAlreadyDeletedException exception = assertThrows(
                UserAlreadyDeletedException.class,
                () -> userService.getUserDetails(1L)
        );

        assertEquals("User is permanently deleted", exception.getMessage());
    }

    @Test
    void updateUser_shouldUpdateUserSuccessfully() {
        UserRequestDAO updateRequest = new UserRequestDAO();
        updateRequest.setAuthUserId(100L);
        updateRequest.setName("John Updated");
        updateRequest.setContactNumber("9999999999");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDAO response = userService.updateUser(1L, updateRequest);

        assertEquals("John Updated", response.getName());
        assertEquals("9999999999", response.getContactNumber());
        assertEquals("User updated successfully", response.getMessage());
        assertNotNull(user.getUpdatedAt());

        verify(userRepository).findById(1L);
        verify(userRepository).save(user);
    }

    @Test
    void updateUser_shouldRejectChangingAuthUserId() {
        UserRequestDAO updateRequest = new UserRequestDAO();
        updateRequest.setAuthUserId(999L);
        updateRequest.setName("John Updated");
        updateRequest.setContactNumber("9999999999");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.updateUser(1L, updateRequest)
        );

        assertEquals("Auth User ID cannot be changed", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void updateUser_shouldThrowWhenUserIsInactive() {
        user.setInActiveAt(LocalDateTime.now());
        UserRequestDAO updateRequest = new UserRequestDAO();
        updateRequest.setAuthUserId(100L);
        updateRequest.setName("John Updated");

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(UserInactiveException.class, () -> userService.updateUser(1L, updateRequest));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void addAddress_shouldAddAddressSuccessfully() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDAO response = userService.addAddress(1L, addressRequest);

        assertNotNull(response);
        assertEquals("Address added successfully", response.getMessage());
        assertEquals(1, user.getAddress().size());
        assertEquals("Delhi", user.getAddress().get(0).getCity());
        assertEquals(user, user.getAddress().get(0).getUser());
        assertNotNull(user.getUpdatedAt());

        verify(userRepository).save(user);
    }

    @Test
    void addAddress_shouldInitializeAddressListWhenNull() {
        user.setAddress(null);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponseDAO response = userService.addAddress(1L, addressRequest);

        assertNotNull(response);
        assertNotNull(user.getAddress());
        assertEquals(1, user.getAddress().size());
        verify(userRepository).save(user);
    }

    @Test
    void addAddress_shouldThrowWhenAddressRequestIsNull() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(IllegalArgumentException.class, () -> userService.addAddress(1L, null));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void softDeleteUser_shouldDeactivateUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.softDeleteUser(1L);

        assertNotNull(user.getInActiveAt());
        assertNotNull(user.getUpdatedAt());
        verify(userRepository).save(user);
    }

    @Test
    void softDeleteUser_shouldThrowWhenAlreadyInactive() {
        user.setInActiveAt(LocalDateTime.now());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserInactiveException exception = assertThrows(
                UserInactiveException.class,
                () -> userService.softDeleteUser(1L)
        );

        assertEquals("User is already inactive", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_shouldMarkUserAsDeleted() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.deleteUser(1L);

        assertNotNull(user.getDeletedAt());
        assertNotNull(user.getUpdatedAt());
        verify(userRepository).save(user);
    }

    @Test
    void restoreUser_shouldRestoreInactiveUser() {
        user.setInActiveAt(LocalDateTime.now());
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.restoreUser(1L);

        assertNull(user.getInActiveAt());
        assertNotNull(user.getUpdatedAt());
        verify(userRepository).save(user);
    }

    @Test
    void restoreUser_shouldThrowWhenAlreadyActive() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserAlreadyActiveException exception = assertThrows(
                UserAlreadyActiveException.class,
                () -> userService.restoreUser(1L)
        );

        assertEquals("User is already active", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getAllUsers_shouldReturnOnlyActiveUsers() {
        User inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setAuthUserId(200L);
        inactiveUser.setName("Inactive User");
        inactiveUser.setAddress(new ArrayList<>());
        inactiveUser.setInActiveAt(LocalDateTime.now());

        User deletedUser = new User();
        deletedUser.setId(3L);
        deletedUser.setAuthUserId(300L);
        deletedUser.setName("Deleted User");
        deletedUser.setAddress(new ArrayList<>());
        deletedUser.setDeletedAt(LocalDateTime.now());

        when(userRepository.findAll()).thenReturn(List.of(user, inactiveUser, deletedUser));

        List<UserResponseDAO> response = userService.getAllUsers();

        assertNotNull(response);
        assertEquals(1, response.size());
        assertEquals("John Doe", response.get(0).getName());
        assertEquals(100L, response.get(0).getAuthUserId());

        verify(userRepository).findAll();
    }

    @Test
    void getAllUsers_shouldReturnEmptyListWhenNoActiveUsers() {
        User inactiveUser = new User();
        inactiveUser.setAuthUserId(200L);
        inactiveUser.setAddress(new ArrayList<>());
        inactiveUser.setInActiveAt(LocalDateTime.now());

        User deletedUser = new User();
        deletedUser.setAuthUserId(300L);
        deletedUser.setAddress(new ArrayList<>());
        deletedUser.setDeletedAt(LocalDateTime.now());

        when(userRepository.findAll()).thenReturn(List.of(inactiveUser, deletedUser));

        List<UserResponseDAO> response = userService.getAllUsers();

        assertNotNull(response);
        assertTrue(response.isEmpty());
    }

    @Test
    void createUserFromEvent_shouldThrowWhenEventIsNull() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUserFromEvent(null)
        );

        assertEquals("UserCreatedEvent cannot be null", exception.getMessage());
        verifyNoInteractions(userRepository);
    }

    @Test
    void createUserFromEvent_shouldIgnoreDuplicateAuthUserId() {
        UserCreatedEvent event = new UserCreatedEvent();
        event.setAuthUserId(100L);
        event.setName("John Doe");
        event.setContactNumber("9876543210");

        when(userRepository.existsByAuthUserId(100L)).thenReturn(true);

        userService.createUserFromEvent(event);

        verify(userRepository).existsByAuthUserId(100L);
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserFromEvent_shouldThrowWhenAuthUserIdIsNull() {
        UserCreatedEvent event = new UserCreatedEvent();
        event.setName("John Doe");
        event.setContactNumber("9876543210");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.createUserFromEvent(event)
        );

        assertEquals("Auth User ID cannot be null", exception.getMessage());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createUserFromEvent_shouldCreateUserSuccessfully() {
        UserCreatedEvent event = new UserCreatedEvent();
        event.setAuthUserId(100L);
        event.setName("John Doe");
        event.setContactNumber("9876543210");

        when(userRepository.existsByAuthUserId(100L)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        userService.createUserFromEvent(event);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());

        User savedUser = userCaptor.getValue();
        assertEquals(100L, savedUser.getAuthUserId());
        assertEquals("John Doe", savedUser.getName());
        assertEquals("9876543210", savedUser.getContactNumber());
        assertNotNull(savedUser.getCreatedAt());
    }
}
