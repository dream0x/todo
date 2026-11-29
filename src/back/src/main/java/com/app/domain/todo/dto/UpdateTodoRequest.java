package com.app.domain.todo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateTodoRequest(
    @NotBlank @Size(max = 255) String name,
    @NotNull @Size(max = 255) String description,
    @NotNull Boolean completed,
    @NotNull Integer version) {
}
