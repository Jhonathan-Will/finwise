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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

        if(passwordEncoder.matches(body.password(), user.getPassword())) {
            String refresh = this.refreshTokenService.updateToken(user);

            String token = this.tokenService.generateToken(user);

            return ResponseEntity.ok(new AuthResponseDTO(user.getName(), token, refresh));
        }

        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/signing")
    public ResponseEntity<AuthResponseDTO> signing(@RequestBody @Valid UserCreateDTO body) throws Exception{
        UserModel user = this.userService.createUser(body);
        String refresh = this.refreshTokenService.createToken(user);
        return ResponseEntity.ok(new AuthResponseDTO(user.getName(), this.tokenService.generateToken(user), refresh));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponseDTO> refresh(@RequestBody RefreshRequestDTO request) {
        String login = this.tokenService.payload(request.access());
        UserModel user = this.userRepository.findByEmail(login).orElseThrow(() -> new ResourceNotFoundException("Not founded user with this credentials"));
        if(!this.refreshTokenService.validateToken(request.refresh())){
            String refresh = this.refreshTokenService.updateToken(user);
            return ResponseEntity.ok(new AuthResponseDTO(user.getName(), this.tokenService.generateToken(user), refresh));
        }

        return ResponseEntity.ok(new AuthResponseDTO(user.getName(), this.tokenService.generateToken(user), request.refresh()));
    }

    @PostMapping("/logout")
    public ResponseEntity<AuthResponseDTO> logout(@RequestBody LogoutDTO request){
        if(this.refreshTokenService.validateToken(request.access())) this.refreshTokenService.revokeToken(request.access());

        return ResponseEntity.ok(new AuthResponseDTO(null, null, null));
    }
}
