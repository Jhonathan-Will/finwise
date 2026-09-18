package com.project.finwise.security;

import com.project.finwise.exception.AuthenticationException;
import com.project.finwise.model.RefreshTokenModel;
import com.project.finwise.model.UserModel;
import com.project.finwise.repository.RefreshTokenRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
public class RefreshTokenService {

    @Value("${api.security.token.refresh.expiredAt}")
    private String refreshExpiredAt;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    public String createToken(UserModel user){
        RefreshTokenModel token = refreshTokenRepository.save(new RefreshTokenModel(user, UUID.randomUUID().toString(), LocalDateTime.now().plusSeconds(Long.parseLong(refreshExpiredAt)).toInstant(ZoneOffset.of("-3")), false));

        return token.getToken();
    }

    public boolean validateToken(String token){
         RefreshTokenModel tokenModel = refreshTokenRepository.findByToken(token).orElseThrow(() -> new AuthenticationException("No possible to find a refresh token with the provided token"));

         if(tokenModel.getExpiredAt().isBefore(Instant.now()) || tokenModel.isRevoked() ){
             tokenModel.setRevoked(true);
             refreshTokenRepository.save(tokenModel);
             return false;
         }

         return true;
    }

    public String updateToken(UserModel user){
        RefreshTokenModel token = this.refreshTokenRepository.findByUser(user).orElseThrow(() -> new AuthenticationException("No possible to find a refresh token for this user"));

        token.setToken(UUID.randomUUID().toString());
        token.setExpiredAt(LocalDateTime.now().plusSeconds(Long.parseLong(refreshExpiredAt)).toInstant(ZoneOffset.of("-3")));
        if(token.isRevoked()) token.setRevoked(false);

        return this.refreshTokenRepository.save(token).getToken();
    }

    public void revokeToken(String token){
        RefreshTokenModel refresh = this.refreshTokenRepository.findByToken(token).orElseThrow(() -> new AuthenticationException("No possible to find a refresh token for this user"));
        refresh.setRevoked(true);

        this.refreshTokenRepository.save(refresh);
    }
}
