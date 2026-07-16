package com.project.finwise.repository;

import com.project.finwise.dto.UserCreateDTO;
import com.project.finwise.model.UserModel;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

@DataJpaTest 
@ActiveProfiles("test")
public class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;
    @Autowired
    EntityManager entityManager;

    @Test
    void testExistsByEmail() {

    }

    @Test
    @DisplayName("Should return the user of the database")
    void testFindByEmail() {
        String email = "teste@gmail.com";
        UserCreateDTO data = new UserCreateDTO("JhonathanTest", email, "1234567");
        this.createUser(data);

        Optional<UserModel> foundedUser = this.userRepository.findByEmail(email);

        assertThat(foundedUser.isPresent()).isTrue();
    }

    @Test
    void testFindByNameContainingIgnoreCase() {

    }

    private UserModel createUser(UserCreateDTO data) {
        UserModel newUser = new UserModel(data);
        this.entityManager.persist(newUser);
        return newUser;
    }
}
