package com.project.finwise.service;

import com.project.finwise.dto.UserCreateDTO;
import com.project.finwise.model.UserModel;
import com.project.finwise.repository.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("Should return a UserModel when created successfully")
    void createUserSuccess() throws Exception {

        UserCreateDTO newUser =
                new UserCreateDTO(
                        "Jhonathan Teste",
                        "teste@gmail.com",
                        "12345"
                );

        when(userRepository.existsByEmail("teste@gmail.com"))
                .thenReturn(false);

        when(userRepository.save(any(UserModel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserModel result = userService.createUser(newUser);

        assertNotNull(result);
        assertEquals("Jhonathan Teste", result.getName());
        assertEquals("teste@gmail.com", result.getEmail());
    }

    @Test
    @DisplayName("should return a user of UserModel after search for the user by the id received by param")
    void getUserSuccess() {
        UserModel user = new UserModel(new UserCreateDTO("Jhonathan", "teste@gmail.com", "12345"));
        user.setId(1);

        when(userRepository.findById(1)).thenReturn(Optional.of(user));

        Optional<UserModel> result = userService.getUser(1);

        assertNotNull(user);
        assertEquals(1, result.get().getId());
        assertEquals("Jhonathan", result.get().getName());
    }
}