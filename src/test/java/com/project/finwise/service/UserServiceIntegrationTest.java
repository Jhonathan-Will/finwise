package com.project.finwise.service;

import com.project.finwise.dto.UserCreateDTO;
import com.project.finwise.exception.ConflictDataException;
import com.project.finwise.exception.DataMissingException;
import com.project.finwise.exception.InvalidSearchParameterException;
import com.project.finwise.exception.ResourceNotFoundException;
import com.project.finwise.model.UserModel;
import com.project.finwise.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@AutoConfigureTestDatabase
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserServiceIntegrationTest {

    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    private UserModel user;

    @BeforeAll
    void setup() throws Exception {
        UserCreateDTO data = new UserCreateDTO("Jhonathan", "teste@gmail.com", "12345");

        user = userService.createUser(data);
    }

    @Test
    @DisplayName("Should create a user and return a user of class UserModel")
    void createUserSuccess() throws Exception {
        UserCreateDTO data = new UserCreateDTO("Jhonathan Teste", "jhonathanteste@gmail.com", "12345");

        UserModel newUser = userService.createUser(data);

        assertNotNull(newUser);
        assertTrue(userRepository.existsByEmail(data.email()));

    }

    @Test
    @DisplayName("Should throw a ConflictDataException with the Http Status of 409 (CONFLICT)")
    void createUserConflictDataException()  {
        UserCreateDTO data = new UserCreateDTO("Jhonathan Teste", "jhonathanteste@gmail.com", "12345");

        ConflictDataException exception = assertThrowsExactly(ConflictDataException.class,
                () -> userService.createUser(data));

        assertEquals("Email already exists", exception.getMessage());
    }

    @Test
    @DisplayName("Should return the user search by the id with the class UserModel")
    void getUserSuccess() {
        Optional<UserModel> found = userService.getUser(user.getId());

        assertTrue(found.isPresent());
        assertEquals(user.getId(), found.get().getId());
    }

    @Test
    @DisplayName("Throw a ResourceNotFoundException with the Http Status 404")
    void getUserResourceNotFoundException() {
        int id = 99;

        ResourceNotFoundException exception = assertThrowsExactly(
                ResourceNotFoundException.class,
                () -> userService.getUser(id)
        );

        assertEquals("Not found user with id: " + id, exception.getMessage());
    }

    @Test
    @DisplayName("Throw a InvalidSearchParameterException with the Http Status 400")
    void getUserInvalidSearchParameterException() {

        InvalidSearchParameterException exception = assertThrowsExactly(
                InvalidSearchParameterException.class,
                () -> userService.getUser(null)
        );

        assertEquals("At least one search parameter must be provide", exception.getMessage());
    }

    @Test
    @DisplayName("Should return a user updated")
    void updateUser() {
        int id = user.getId();
        String nameToUpdate = "Joaquim Testado";
        UserModel user = userService.getUser(id).get();

        assertNotEquals(nameToUpdate, user.getName());

        user.setName(nameToUpdate);
        UserModel result = userService.updateUser(id, user);

        assertNotNull(result);
        assertEquals(nameToUpdate, result.getName());
    }

    @Test
    @DisplayName("Should throw a DataMissingException when the new data to update is null with Http Status 422")
    void updateUserDataMissingException() {

        DataMissingException exception = assertThrowsExactly(
                DataMissingException.class,
                () -> userService.updateUser(user.getId(), null)
        );

        assertEquals("Disabled to update the user with null data", exception.getMessage());
    }

    @Test
    @DisplayName("Should throw a ResourceNotFoundException when no existing user with the id provided")
    void updateUserResourceNotFoundException(){
        int id = 99;

        ResourceNotFoundException exception = assertThrowsExactly(
                ResourceNotFoundException.class,
                () -> userService.updateUser(id, null)
        );

        assertEquals("Not found user with id: " + id, exception.getMessage());
    }

    @Test
    @DisplayName("Should throw a InvalidSearchParameter when the id provided is null")
    void updateUserInvalidSearchParameter() {

        InvalidSearchParameterException exception = assertThrowsExactly(
                InvalidSearchParameterException.class,
                () -> userService.updateUser(null, null)
        );

        assertEquals("At least one search parameter must be provide", exception.getMessage());
    }
}