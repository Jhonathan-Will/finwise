package com.project.finwise.controller;

import com.project.finwise.dto.*;
import com.project.finwise.exception.ResourceNotFoundException;
import com.project.finwise.model.UserModel;
import com.project.finwise.repository.UserRepository;
import com.project.finwise.security.RefreshTokenService;
import com.project.finwise.security.TokenService;
import com.project.finwise.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ResponseCookie;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody @Valid LoginRequestDTO body){
        UserModel user = this.userRepository.findByEmail(body.email()).orElseThrow(() -> new ResourceNotFoundException("Not founded user with this credentials"));

        if(passwordEncoder.matches(body.password(), user.getPassword())){

            String token = this.tokenService.generateToken(user);

            return ResponseEntity.ok()
                    .header(HttpHeaders.SET_COOKIE, ResponseCookie.from("refresh", this.refreshTokenService.updateToken(user))
                            .httpOnly(true)
                            .sameSite("Lax")
                            .path("/")
                            .maxAge(Duration.ofDays(7)).build().toString())
                    .body(new AuthResponseDTO(user.getId(), user.getName(), token));
        }

        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/signing")
    public ResponseEntity<AuthResponseDTO> signing(@RequestBody @Valid UserCreateDTO body) throws Exception{
        UserModel user = this.userService.createUser(body);

        return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, ResponseCookie.from("refresh", this.refreshTokenService.createToken(user))
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(7)).build().toString())
        .body(new AuthResponseDTO(user.getId(), user.getName(), this.tokenService.generateToken(user)));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@CookieValue(name= "refresh", defaultValue="Cookie not found") String refresh) {
        UserModel user = this.refreshTokenService.getOwner(refresh).orElseThrow(() -> new ResourceNotFoundException("Not founded user with this credentials"));
        if(!this.refreshTokenService.validateToken(refresh)){
            return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, ResponseCookie.from("refresh", this.refreshTokenService.updateToken(user))
                    .httpOnly(true)
                    .sameSite("Lax")
                    .path("/")
                    .maxAge(Duration.ofDays(7)).build().toString())
            .body(new AuthResponseDTO(user.getId(), user.getName(), this.tokenService.generateToken(user)));
        }

        return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, ResponseCookie.from("refresh", refresh)
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ofDays(7)).build().toString())
        .body(new AuthResponseDTO(user.getId(), user.getName(), this.tokenService.generateToken(user)));
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthResponseDTO> logout(@RequestBody LogoutDTO request){
        if(this.refreshTokenService.validateToken(request.access())) this.refreshTokenService.revokeToken(request.access());

        return ResponseEntity.ok()
        .header(HttpHeaders.SET_COOKIE, ResponseCookie.from("refresh", "")
                .httpOnly(true)
                .sameSite("Lax")
                .path("/")
                .maxAge(Duration.ZERO).build().toString())
        .body(new AuthResponseDTO(null, null, null));
    }
}
