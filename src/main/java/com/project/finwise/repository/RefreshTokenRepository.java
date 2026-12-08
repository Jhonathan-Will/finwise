package com.project.finwise.repository;

import com.project.finwise.model.RefreshTokenModel;
import com.project.finwise.model.UserModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenModel, Integer> {
    Optional<RefreshTokenModel> findByToken(String token);

    Optional<RefreshTokenModel> findByUser(UserModel user);
}
