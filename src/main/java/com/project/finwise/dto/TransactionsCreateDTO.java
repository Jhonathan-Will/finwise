package com.project.finwise.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.project.finwise.model.TransactionsType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Size;
import lombok.NonNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionsCreateDTO(

        @NonNull
        @Size(max = 200)
        String description,

        @NonNull
        @DecimalMin(value = "0.01", message = "O preço deve ser maior que zero")
        @Digits(integer = 10, fraction = 2, message = "O preço deve ter no máximo 8 dígitos inteiros e 2 casas decimais")
        BigDecimal amount,

        @NonNull
        TransactionsType type,

        @NonNull
        @JsonFormat(pattern = "dd/MM/yyyy")
        LocalDate date,

        @NonNull
        Integer id_user,

        @NonNull
        Integer id_category,

        @NonNull
        Integer id_paymentMethod

) {
}
