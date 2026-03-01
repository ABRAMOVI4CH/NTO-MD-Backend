package ru.noname.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ru.noname.backend.validation.ValidRegisterTabletRequest;

import java.util.UUID;

@ValidRegisterTabletRequest
public record RegisterTabletRequest(
        @NotBlank
        @Pattern(regexp = "^[a-zA-Z0-9.]+$", message = "Username can only contain letters, digits and dot")
        @Size(max = 255)
        String name,
        @NotBlank String password,
        @NotNull UUID placeId
) {
}
