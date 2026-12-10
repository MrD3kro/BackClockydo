package com.tasks.clockydo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record TareaRequest(
        @NotBlank(message = "El nombre no puede estar vacío")
        @Size(max = 120, message = "El nombre no puede superar los 120 caracteres")
        String name,

        String description,

        @NotNull(message = "La fecha de entrega es requerida")
        LocalDate dueDate,

        @NotBlank(message = "El estado es obligatorio")
        String status,

        Integer focusSessions,

        Long focusSeconds) {
}
