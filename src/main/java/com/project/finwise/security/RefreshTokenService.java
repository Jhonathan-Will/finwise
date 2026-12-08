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
import java.util.Optional;
import java.util.UUID;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

@Service
public class RefreshTokenService {

    @Value("${api.security.token.refresh.expiredAt}")
    private String refreshExpiredAt;

    @Value("${api.security.token.refresh.algorithm}")
    private String refreshAlgorithm;

    @Value("${api.security.token.refresh.secret}")
    private String refreshSecret;

    @Autowired
    private RefreshTokenRepository refreshTokenRepository;

    public String createToken(UserModel user){
        RefreshTokenModel token = refreshTokenRepository.save(new RefreshTokenModel(user, generateToken(), LocalDateTime.now().plusSeconds(Long.parseLong(refreshExpiredAt)).toInstant(ZoneOffset.of("-3")), false));

        return token.getToken();
    }

    public boolean validateToken(String token) {
        if (token == null || !token.contains(".")) return false;

        String[] parts = token.split("\\.", 2);
        if (parts.length != 2) return false;

        String uuid = parts[0];
        String receivedHash = parts[1];
        String expectedHash = generateHash(uuid);

        if (!MessageDigest.isEqual(
                expectedHash.getBytes(StandardCharsets.UTF_8),
                receivedHash.getBytes(StandardCharsets.UTF_8))) {
            return false;
        }

        Optional<RefreshTokenModel> optToken = refreshTokenRepository.findByToken(token);
        if (optToken.isEmpty()) return false;

        RefreshTokenModel tokenModel = optToken.get();
        if (tokenModel.getExpiredAt().isBefore(Instant.now()) || tokenModel.isRevoked()) {
            if (!tokenModel.isRevoked()) {
                tokenModel.setRevoked(true);
                refreshTokenRepository.save(tokenModel);
            }
            return false;
        }

        return true;
    }

    public String updateToken(UserModel user){
        RefreshTokenModel token = this.refreshTokenRepository.findByUser(user).orElseThrow(() -> new AuthenticationException("No possible to find a refresh token for this user"));

        token.setToken(generateToken());
        token.setExpiredAt(LocalDateTime.now().plusSeconds(Long.parseLong(refreshExpiredAt)).toInstant(ZoneOffset.of("-3")));
        if(token.isRevoked()) token.setRevoked(false);

        return this.refreshTokenRepository.save(token).getToken();
    }

    public void revokeToken(String token){
        RefreshTokenModel refresh = this.refreshTokenRepository.findByToken(token).orElseThrow(() -> new AuthenticationException("No possible to find a refresh token for this user"));
        refresh.setRevoked(true);

        this.refreshTokenRepository.save(refresh);
    }

    public Optional<UserModel> getOwner(String token){
        if(validateToken(token)){
            return this.refreshTokenRepository.findByToken(token).map(RefreshTokenModel::getUser);
        }

        return Optional.empty();
    }

    private String generateToken() {
        String uuid = UUID.randomUUID().toString();

        return uuid+'.'+generateHash(uuid);
    }

    private String generateHash(String uuid){
        try{
            Mac mac = Mac.getInstance(refreshAlgorithm);
            SecretKeySpec secretKey = new SecretKeySpec(refreshSecret.getBytes(StandardCharsets.UTF_8), refreshAlgorithm);

            mac.init(secretKey);

            byte[] hash = mac.doFinal(uuid.getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        }catch(Exception ex){
            throw new AuthenticationException("Error to create a refresh token : " + ex.getClass()+" " +ex.getMessage());
        }
    }
}
