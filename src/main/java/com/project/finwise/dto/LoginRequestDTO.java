package com.project.finwise.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(

        @NotBlank(message = "Email is necessary")
        @Email(message = "Invalid email")
        String email,

        @NotBlank(message = "Password is necessary")
        @Size(min = 3, message = "Password al least it must have 8 characters")
        @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[^A-Za-z0-9]).+$",
                message = "Password is weak")
        String password
) {
}
