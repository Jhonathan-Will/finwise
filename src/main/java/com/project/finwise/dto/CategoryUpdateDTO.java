package com.project.finwise.dto;

import com.project.finwise.model.CategoryType;
import lombok.NonNull;

public record CategoryUpdateDTO(
        @NonNull
        Integer id,

        @NonNull
        String name,

        @NonNull
        CategoryType type
) {
}
