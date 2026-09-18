package com.project.finwise.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.project.finwise.exception.AuthenticationException;
import com.project.finwise.model.UserModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
/**
 * Service responsible for the tokens in the program, creating, validating and refreshing tokens for all requests
 */
@Service
public class TokenService {

    @Value("${api.security.token.private-key}")
    private RSAPrivateKey privateKey;

    @Value("${api.security.token.public-key}")
    private RSAPublicKey publicKey;

    @Value("${api.security.token.access.expiredAt}")
    private String accessExpiredAt;

    /**
     * Method that generate a normal token for the user
     * @param user the model user captured for the service
     * @return String that contains the token for validation in all endpoints
     * @throws AuthenticationException when the creation of the token goes wrong
     * @author Jhonathan
     * @since 1.0
     */
    public String generateToken(UserModel user){
        try {
            Algorithm algorithm = Algorithm.RSA256(publicKey, privateKey);
            String token = JWT.create()
                            .withIssuer("login-auth-api")
                    .withSubject(user.getEmail())
                    .withExpiresAt(LocalDateTime.now().plusSeconds(Long.parseLong(accessExpiredAt)).toInstant(ZoneOffset.of("-3")))
                    .sign(algorithm);
            return token;
        }catch(JWTCreationException ex){
            throw new AuthenticationException("Error while authenticating");
        }
    }

    /**
     * Method that validate the token received in the endpoint
     * @param token String that have to contain the token
     * @return the subject created in the method generateToken or null
     * @author Jhonathan
     * @since 1.0
     */
    public String validateToken(String token){
        try {
            Algorithm algorithm = Algorithm.RSA256(publicKey, null);
            return JWT.require(algorithm)
                    .withIssuer("login-auth-api")
                    .build()
                    .verify(token)
                    .getSubject();
        } catch (JWTVerificationException ex) {
            return null;
        }
    }

    public String payload(String token) {
        return JWT.decode(token).getSubject();
    }
}
