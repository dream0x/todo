package com.app.domain.todo.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
    @NotBlank @Size(max = 255) String name,
    @NotNull @Size(max = 255) String description,
    @NotNull Boolean completed,
    @NotNull Integer version,
    LocalDate dueDate,
    @NotNull List<@NotNull UUID> tagIds,
    @NotNull UUID projectId) {
}
