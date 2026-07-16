package com.project.finwise.controller;

import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.project.finwise.dto.UserCreateDTO;
import com.project.finwise.model.UserModel;
import com.project.finwise.service.UserService;

/**
 * 
 * UserController is a REST controller for handle with user requests. It provides CRUD operations for user, this controller is connected with the UserService class,
 * @author Jhonathan
 * @since 1.0
 */

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;

    UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/create")
    public ResponseEntity<?> createUser(@RequestBody UserCreateDTO userCreateDTO) throws Exception {
        return ResponseEntity.ok().body(userService.createUser(userCreateDTO));
    }
    
    @GetMapping("/search")
    public ResponseEntity<Optional<UserModel>> getUser(
        @RequestParam Integer id
    ) {
        return ResponseEntity.ok().body(userService.getUser(id));
    }
}
