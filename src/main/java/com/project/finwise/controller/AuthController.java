package com.project.finwise.controller;

import com.project.finwise.dto.AuthResponseDTO;
import com.project.finwise.dto.LoginRequestDTO;
import com.project.finwise.dto.UserCreateDTO;
import com.project.finwise.model.UserModel;
import com.project.finwise.repository.UserRepository;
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
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody @Valid LoginRequestDTO body){
        UserModel user = this.userRepository.findByEmail(body.email()).orElseThrow(() -> new RuntimeException("Not founded user with this credentials"));

        if(passwordEncoder.matches(user.getPassword(), body.password())) {
            String token = this.tokenService.generateToken(user);

            return ResponseEntity.ok(new AuthResponseDTO(user.getName(), token));
        }

        return ResponseEntity.badRequest().build();
    }

    @PostMapping("/singin")
    public ResponseEntity<AuthResponseDTO> singin(@RequestBody @Valid UserCreateDTO body) throws Exception{
        UserModel user = this.userService.createUser(body);

        return ResponseEntity.ok(new AuthResponseDTO(user.getName(), this.tokenService.generateToken(user)));
    }
}
