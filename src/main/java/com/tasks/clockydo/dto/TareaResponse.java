package com.tasks.clockydo.dto;

import com.tasks.clockydo.model.Tarea;

import java.time.LocalDate;
import java.time.OffsetDateTime;

public record TareaResponse(
        Long id,
        String name,
        String description,
        LocalDate dueDate,
        String status,
        Integer focusSessions,
        Long focusSeconds,
        OffsetDateTime fechaCreacion) {

    public static TareaResponse desde(Tarea tarea) {
        return new TareaResponse(
                tarea.getId(),
                tarea.getName(),
                tarea.getDescription(),
                tarea.getDueDate(),
                tarea.getStatus(),
                tarea.getFocusSessions(),
                tarea.getFocusSeconds(),
                tarea.getFechaCreacion());
    }
}
