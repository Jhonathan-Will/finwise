package com.project.finwise.dto;

import com.project.finwise.model.CategoryType;

public record CategoryCreateDTO(

    Integer id_user,

    String name,

    CategoryType type

) {

}
