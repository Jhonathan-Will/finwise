package com.project.finwise.dto;

public record AuthResponseDTO(
        String name,
        String token,
        String refresh
) {
}
