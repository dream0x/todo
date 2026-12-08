package com.app.domain.tag.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTagRequest(
    @NotBlank @Size(max = 50) String name) {
}
