package com.project.finwise.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.project.finwise.model.UserModel;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<UserModel, Integer>{
    Optional<UserModel> findByEmail(String email);

    List<UserModel> findByNameContainingIgnoreCase(String name);

    boolean existsByEmail(String email);
}
