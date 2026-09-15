package com.project.finwise.dto;

import com.project.finwise.model.CategoryType;

public record CategoryCreateDTO(

    int id_user,

    String name,

    CategoryType type

) {

}
