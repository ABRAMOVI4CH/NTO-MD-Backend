package ru.noname.backend.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePlaceRequest(@NotBlank String name) {
}
