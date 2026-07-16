package com.project.finwise.dto;

public record UserCreateDTO(
    String name,
    String email,
    String password
) {}
