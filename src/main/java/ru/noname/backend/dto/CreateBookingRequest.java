package ru.noname.backend.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CreateBookingRequest(@NotNull LocalDate date) {
}
